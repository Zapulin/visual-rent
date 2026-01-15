import React, {useState} from 'react';
import {useMutation} from "@tanstack/react-query";
import {useNavigate, useSearchParams} from "react-router-dom";
import {login} from "../services/loginService";
import {useAuth} from "../components/AuthProvider";

const Login = () => {
    const navigate = useNavigate();
    const {loadLogin} = useAuth();
    const [searchParams] = useSearchParams()

    const [usuari, setUsuari] = useState('');
    const [contrasenya, setContrasenya] = useState('');
    const [alert, setAlert] = useState({show: false, message: '', style: 'error'});

    const {mutate, isPending} = useMutation({
        mutationFn: (data) => login(data),
        onSuccess: (data) => {
            loadLogin(data)

            navigate(searchParams.get('redirect') || '/');
        },
        onError: (err) => {
            if (err.status === 401) {
                setAlert({show: true, message: 'Usuari o contrasenya incorrectes.', style: 'error'});
                return
            }
            setAlert({show: true, message: `Error: ${err.message}`, style: 'error'});
        }
    });

    const handleSignUpClick = () => {
        navigate('/signup');
    };

    const enviarForm = (e) => {
        e.preventDefault();
        const userData = {
            "email": usuari,
            "password": contrasenya
        };
        mutate(userData);
    };

    return (
        <div className="flex-1 h-full bg-gray-100 p-8 flex items-center justify-center flex-col">
            <h1 className="text-4xl font-bold text-blue-600 mb-4">Inici de sessió</h1>
            <div className="card bg-white rounded-lg p-2 mt-6 max-w-md w-full shadow-md">
                <form onSubmit={enviarForm} className="card-body">
                    <div className="alert alert-error mb-2" style={{display: alert.show ? 'block' : 'none'}}>
                        {alert.message}
                    </div>

                    <div className="form-control w-full">
                        <label className="label" htmlFor="username">
                            <strong className="label-text">Usuari</strong>
                        </label>
                        <input type="text"
                               name="username"
                               id="username"
                               placeholder="Nom d'usuari"
                               className="input input-bordered w-full"
                               value={usuari}
                               onChange={(e) => setUsuari(e.target.value)}
                               required
                               autoComplete="username"
                        />
                    </div>
                    <div className="form-control w-full">
                        <label className="label" htmlFor="password">
                            <strong className="label-text">Contrasenya</strong>
                        </label>
                        <input type="password"
                               name="password"
                               id="password"
                               placeholder="Contrasenya"
                               className="input input-bordered w-full"
                               value={contrasenya}
                               onChange={(e) => setContrasenya(e.target.value)}
                               required
                               autoComplete="current-password"
                        />
                    </div>

                    <div className="mt-6">
                        <button type="submit" className="btn btn-primary w-full" disabled={isPending}>
                            {isPending ? (
                                <><span className="loading loading-spinner loading-xs"></span> Iniciant sessió...</>
                            ) : (
                                'Iniciar sessió'
                            )}
                        </button>
                    </div>
                </form>
            </div>
            
            <div className="mt-4 text-center">
                <p className="text-gray-600">No tens un compte?</p>
                <button 
                    onClick={handleSignUpClick} 
                    className="btn btn-link text-blue-600 hover:text-blue-700"
                >
                    Registra't ara
                </button>
            </div>
        </div>
    );
};

export default Login;
