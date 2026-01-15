import React, { useState } from 'react';
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { signup } from "../services/signupService";

const SignUp = () => {
    const navigate = useNavigate();

    const [email, setEmail] = useState('');
    const [fullName, setFullName] = useState('');
    const [phoneNumber, setPhoneNumber] = useState('');
    const [password, setPassword] = useState('');

    const [alert, setAlert] = useState({ show: false, message: '', style: 'error' });

    const { mutate, isPending } = useMutation({
        mutationFn: (data) => signup(data),

        onSuccess: () => {
            setAlert({ show: true, message: 'Usuari creat correctament!', style: 'success' });
            setTimeout(() => navigate('/login'), 2000);
        },

        onError: (err) => {
            // CORRECCIÓ: Optional Chaining (?. )
            const status = err.status || err.response?.status;
            
            if (status === 400) {
                setAlert({ show: true, message: "L'email ja existeix o les dades no son vàlides.", style: 'error' });
                return;
            }
            
            const errorMessage = err.message || 'Error desconegut. Intenta-ho de nou.';
            setAlert({ show: true, message: `Error al registrar: ${errorMessage}`, style: 'error' });
        }
    });

    const enviarForm = (e) => {
        e.preventDefault();

        setAlert({ show: false, message: '', style: 'error' });

        const userData = {
            email,
            fullName,
            phoneNumber,
            password
        };

        mutate(userData);
    };

    return (
        <div className="flex-1 h-full bg-gray-100 p-8 flex items-center justify-center flex-col">
            <h1 className="text-4xl font-bold text-blue-600 mb-4">Registre</h1>
            <div className="card bg-white rounded-lg p-2 mt-6 max-w-md w-full shadow-md">
                <form onSubmit={enviarForm} className="card-body">

                    <div className={`alert alert-${alert.style} mb-2`} style={{ display: alert.show ? 'block' : 'none' }}>
                        {alert.message}
                    </div>

                    <div className="form-control w-full">
                        <label className="label" htmlFor="email">
                            <strong className="label-text">Email</strong>
                        </label>
                        <input 
                            id="email"
                            type="email"
                            placeholder="Correu electrònic"
                            className="input input-bordered w-full"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                            autoComplete="email" />
                    </div>

                    <div className="form-control w-full">
                        <label className="label" htmlFor="fullName">
                            <strong className="label-text">Nom complet</strong>
                        </label>
                        <input 
                            id="fullName"
                            type="text"
                            placeholder="Nom i cognoms"
                            className="input input-bordered w-full"
                            value={fullName}
                            onChange={(e) => setFullName(e.target.value)}
                            required
                            autoComplete="name" />
                    </div>

                    <div className="form-control w-full">
                        <label className="label" htmlFor="phoneNumber">
                            <strong className="label-text">Telèfon</strong>
                        </label>
                        <input 
                            id="phoneNumber"
                            type="tel" 
                            placeholder="Número de telèfon"
                            className="input input-bordered w-full"
                            value={phoneNumber}
                            onChange={(e) => setPhoneNumber(e.target.value)}
                            required
                            autoComplete="tel" />
                    </div>

                    <div className="form-control w-full">
                        <label className="label" htmlFor="password">
                            <strong className="label-text">Contrasenya</strong>
                        </label>
                        <input 
                            id="password"
                            type="password"
                            placeholder="Contrasenya"
                            className="input input-bordered w-full"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            autoComplete="new-password" />
                    </div>

                    <div className="mt-6">
                        <button type="submit" className="btn btn-primary w-full" disabled={isPending}>
                            {isPending ? (
                                <>
                                    <span className="loading loading-spinner loading-xs"></span>{' '}
                                    Registrant...
                                </>
                            ) : (
                                'Registrar'
                            )}
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
};

export default SignUp;