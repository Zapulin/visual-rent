import React, {useEffect, useState} from 'react';
import './Toast.css';

const toastEventManager = new EventTarget();

// Funcio trigger
export const toast = {
    show: (message, css = "success") => {
        toastEventManager.dispatchEvent(new CustomEvent('showtoast', {detail: {message, type: 'alert-' + css}}));
    },
};

// Funcio d'escolta
export function ToastContainer() {
    const [toastState, setToastState] = useState({show: false, message: '', type: 'alert-info'});

    useEffect(() => {
        const handleShowToast = (e) => {
            setToastState({show: true, message: e.detail.message, type: e.detail.type});
            setTimeout(() => {
                setToastState({show: false, message: '', type: 'alert-info'});
            }, 5000);
        };

        toastEventManager.addEventListener('showtoast', handleShowToast);
        return () => {
            toastEventManager.removeEventListener('showtoast', handleShowToast);
        };
    }, []);

    if (!toastState.show) {
        return null;
    }

    return (
        <div className="toast toast-bottom toast-right z-50">
            <div className={`alert ${toastState.type}`}>
                <span>{toastState.message}</span>
            </div>
        </div>
    );
}