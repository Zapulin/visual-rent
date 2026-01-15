import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../components/AuthProvider';
import { getUserById, updateUser } from '../services/userService';
import { toast } from '../components/Toast';
import FormSection from '../components/FormSection';

export default function EditProfile() {
    const { user, loadLogin } = useAuth();
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        fullName: '',
        email: '',
        phoneNumber: ''
    });
    const [errors, setErrors] = useState({});
    const [isLoading, setIsLoading] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);

    useEffect(() => {
        if (user?.id) {
            getUserById(user.id)
                .then(userData => {
                    setFormData({
                        fullName: userData.fullName || '',
                        email: userData.email || '',
                        phoneNumber: userData.phoneNumber || ''
                    });
                    setIsLoading(false);
                })
                .catch(error => {
                    console.error('Error carregant dades de l\'usuari:', error);
                    toast.show('Error al carregar les dades', 'error');
                    setIsLoading(false);
                });
        }
    }, [user?.id]);

    const validateForm = () => {
        const newErrors = {};
        
        if (!formData.fullName || formData.fullName.trim() === '') {
            newErrors.fullName = 'El nom complet és obligatori';
        }
        
        const email = (formData.email || '').trim();
        if (!email) {
            newErrors.email = 'L\'email és obligatori';
        } else if (!isValidEmail(email)) {
            newErrors.email = 'L\'email no és vàlid';
        }
        
        if (!formData.phoneNumber || formData.phoneNumber.trim() === '') {
            newErrors.phoneNumber = 'El telèfon és obligatori';
        }
        
        return newErrors;
    };

    function isValidDomainLabel(label) {
        // label: 1-63 chars, letters/digits/hyphen, no leading/trailing hyphen
        if (label.length === 0 || label.length > 63) return false;
        if (label.startsWith('-') || label.endsWith('-')) return false;
        // valida con regex simple (no cuantificadores anidados problemáticos)
        return /^[A-Za-z0-9-]{1,63}$/.test(label);
    }

    function validateLocalPart(local) {
        if (local.length === 0 || local.length > 64) return false;
        if (local.startsWith('.') || local.endsWith('.') || local.includes('..')) return false;
        // permitir la mayoría de caracteres en la parte local excepto espacios y control chars
        // usamos una comprobación básica: no espacios
        return local.indexOf(' ') === -1;
    }

    function validateDomainPart(domain) {
        if (domain.length === 0 || domain.length > 253) return false;
        if (domain.startsWith('.') || domain.endsWith('.') || domain.includes('..')) return false;
        if (domain.indexOf('.') === -1) return false;

        const labels = domain.split('.');
        return labels.every(isValidDomainLabel);
    }

    function isValidEmail(email) {
        if (email.length > 254) return false;
        if (email.indexOf(' ') !== -1) return false;

        const at = email.indexOf('@');
        if (at <= 0 || at !== email.lastIndexOf('@') || at === email.length - 1) return false;

        const local = email.slice(0, at);
        const domain = email.slice(at + 1);

        return validateLocalPart(local) && validateDomainPart(domain);
    }

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
        // Limpiar error del campo que se está editando
        if (errors[name]) {
            setErrors(prev => ({ ...prev, [name]: '' }));
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        const validationErrors = validateForm();
        if (Object.keys(validationErrors).length > 0) {
            setErrors(validationErrors);
            return;
        }

        setIsSubmitting(true);

        try {
            await updateUser(user.id, {
                fullName: formData.fullName,
                email: formData.email,
                phoneNumber: formData.phoneNumber
            });

            // Actualizar los datos del usuario en el contexto
            loadLogin({
                ...user,
                fullName: formData.fullName,
                email: formData.email,
                phoneNumber: formData.phoneNumber
            });

            toast.show('Dades actualitzades correctament', 'success');
            setTimeout(() => navigate('/'), 1500);
        } catch (error) {
            console.error('Error actualitzant usuari:', error);
            toast.show('Error al guardar els canvis', 'error');
            setErrors({ submit: 'Error al guardar els canvis. Si us plau, torna-ho a intentar.' });
        } finally {
            setIsSubmitting(false);
        }
    };

    if (isLoading) {
        return (
            <div className="container mx-auto p-6">
                <div className="text-center">Carregant...</div>
            </div>
        );
    }

    return (
        <div className="container mx-auto p-6">
            <h1 className="text-3xl font-bold mb-6">Modificar Dades Personals</h1>
            
            <FormSection title="Informació Personal">
                <form onSubmit={handleSubmit} className="space-y-4">
                    <div>
                        <label htmlFor="fullName" className="block text-sm font-medium text-gray-700 mb-1">
                            Nom Complet *
                        </label>
                        <input
                            type="text"
                            id="fullName"
                            name="fullName"
                            value={formData.fullName}
                            onChange={handleChange}
                            className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 ${
                                errors.fullName ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-brand-primary'
                            }`}
                        />
                        {errors.fullName && (
                            <p className="mt-1 text-sm text-red-600">{errors.fullName}</p>
                        )}
                    </div>

                    <div>
                        <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-1">
                            Email *
                        </label>
                        <input
                            type="email"
                            id="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 ${
                                errors.email ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-brand-primary'
                            }`}
                        />
                        {errors.email && (
                            <p className="mt-1 text-sm text-red-600">{errors.email}</p>
                        )}
                    </div>

                    <div>
                        <label htmlFor="phoneNumber" className="block text-sm font-medium text-gray-700 mb-1">
                            Telèfon *
                        </label>
                        <input
                            type="tel"
                            id="phoneNumber"
                            name="phoneNumber"
                            value={formData.phoneNumber}
                            onChange={handleChange}
                            className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 ${
                                errors.phoneNumber ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-brand-primary'
                            }`}
                        />
                        {errors.phoneNumber && (
                            <p className="mt-1 text-sm text-red-600">{errors.phoneNumber}</p>
                        )}
                    </div>

                    {errors.submit && (
                        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                            {errors.submit}
                        </div>
                    )}

                    <div className="flex gap-4">
                        <button
                            type="submit"
                            disabled={isSubmitting}
                            className="bg-brand-primary text-white px-6 py-2 rounded-md hover:bg-brand-primary/90 disabled:opacity-50 disabled:cursor-not-allowed"
                        >
                            {isSubmitting ? 'Guardant...' : 'Guardar Canvis'}
                        </button>
                        <button
                            type="button"
                            onClick={() => navigate('/')}
                            className="bg-gray-300 text-gray-700 px-6 py-2 rounded-md hover:bg-gray-400"
                        >
                            Cancel·lar
                        </button>
                    </div>
                </form>
            </FormSection>
        </div>
    );
}
