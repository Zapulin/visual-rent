import React from 'react';
import {Navigate, Outlet, useLocation} from 'react-router-dom';
import PropTypes from 'prop-types';
import Forbidden from "./Forbidden";
import {useAuth} from "./AuthProvider";

export const AuthRequirement = ({
                                    loggedIn = true,
                                    requiredRole = null,
                                    redirectTo = '/'
                                }) => {
    const {user, isAuthenticated, isLoading} = useAuth();
    const location = useLocation();

    if (isLoading) {
        return null;
    }

    if (loggedIn === false) {
        if (isAuthenticated) {
            return <Navigate to={redirectTo} replace/>; // not allowed when authenticated
        }
        return <Outlet/>;
    }

    if (loggedIn !== true) {
        return <Outlet/>; // no-op
    }

    if (!isAuthenticated) {
        return <Navigate to="/login" state={{from: location}} replace/>; // not allowed when *not* authenticated
    }

    if (requiredRole) {
        const hasRole = Array.isArray(requiredRole)
            ? requiredRole.includes(user?.role)
            : user?.role === requiredRole;

        if (!hasRole) {
            return <Forbidden />;
        }
    }

    return <Outlet/>;
};

AuthRequirement.propTypes = {
    loggedIn: PropTypes.bool,
    requiredRole: PropTypes.oneOfType([PropTypes.string, PropTypes.array]),
    redirectTo: PropTypes.string,
};