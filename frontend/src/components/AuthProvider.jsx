import React, {createContext, useContext, useEffect, useMemo, useCallback} from 'react';
import {useQuery, useQueryClient} from '@tanstack/react-query';
import {me} from '../services/loginService';
import { userHttp } from '../services/httpService';
import { toast } from './Toast';
import PropTypes from 'prop-types';

const AuthContext = createContext(null);

export const AuthProvider = ({children}) => {
    const queryClient = useQueryClient();

    const {data: user, isLoading, isError} = useQuery({
        queryKey: ['me'],
        queryFn: async () => {
            const response = await me();
            return response.data;
        },
        initialData: () => {
            const stored = localStorage.getItem('user:info');
            return stored ? JSON.parse(stored) : undefined;
        },
        initialDataUpdatedAt: 0,
        retry: false,
        staleTime: 1000 * 60 * 5, // 5 minuts
    });

    useEffect(() => {
        if (user) {
            localStorage.setItem('user:info', JSON.stringify(user));
        }
    }, [user]);

    useEffect(() => {
        if (isError) {
            localStorage.removeItem('user:info');
        }
    })

    const logoutFn = useCallback(async () => {
        try {
            await userHttp.post('/auth/logout', {}, { withCredentials: true });
        } catch (e) {
            console.warn('Backend logout failed or not present', e?.response?.data || e.message || e);
        }

        try {
            queryClient.setQueryData(['me'], null);
            queryClient.removeQueries(['me']);
        } catch (e) {
            console.warn('Failed clearing react-query on logout', e);
        }

        try { localStorage.removeItem('user:info'); } catch (e) { console.warn('Failed removing user:info from localStorage', e); }
        // show confirmation toast (best-effort)
        try { toast.show('Sessió tancada', 'success'); } catch (e) { console.warn('Toast show failed', e); }
    }, [queryClient]);

    const value = useMemo(() => ({
        // Estat
        user: user || null,
        isAuthenticated: !!user,
        isLoading,
        isError,
        // Accions
        loadLogin: (data) => {
            queryClient.setQueryData(['me'], data);
        },
        logout: logoutFn
    }), [user, isLoading, isError, queryClient, logoutFn]);

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
};
AuthProvider.propTypes = {
    children: PropTypes.node.isRequired,
}

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
};