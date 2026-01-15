import React, {useState, useEffect} from 'react';
import PropTypes from 'prop-types';
import {getProductItems} from '../services/productService';
import {useAuth} from "./AuthProvider";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import {createAlert} from "../services/alertService";
import {useNavigate} from "react-router-dom";
import {toast} from "./Toast";

const ProductCard = ({id, imageUrl, name, category, price, dailyPrice, available, showAvailability = false, startDate, endDate, onConfirmAdd, subscribed}) => {
    const [showModal, setShowModal] = useState(false);
    const [selectedSerial, setSelectedSerial] = useState(null);
    const [computedTotal, setComputedTotal] = useState(null);
    const [loadingSerial, setLoadingSerial] = useState(false);
    const [computedDays, setComputedDays] = useState(null);
    const [computedDailyPrice, setComputedDailyPrice] = useState(null);
    const {isAuthenticated, user} = useAuth();
    const navigate = useNavigate();
    const queryClient = useQueryClient();

    const openSummary = async () => {
        if (!available || !showAvailability || !startDate || !endDate) return;
        setLoadingSerial(true);
        try {
            const items = await getProductItems(id);
            const item = (Array.isArray(items) && items.length) ? items[0] : null;
            setSelectedSerial(item.serialNumber);

            // calc days inclusive
            const start = new Date(startDate);
            const end = new Date(endDate);
            const days = Math.round((end - start) / (1000 * 60 * 60 * 24)) + 1;

            const totalPrice = dailyPrice * days;
            setSelectedSerial(item.serialNumber);
            setComputedTotal(totalPrice);
            setComputedDays(days);
            setComputedDailyPrice(dailyPrice);
            setShowModal(true);

        } catch (err) {
            console.error('Error fetching items', err);
            alert('No s\'ha pogut obtenir el serial de l\'item');
        } finally {
            setLoadingSerial(false);
        }
    }

    const handleConfirm = () => {
        if (onConfirmAdd) onConfirmAdd(id, name, startDate, endDate);

        setShowModal(false);
    }

    useEffect(() => {
        if (!showModal) return;
        const onKey = (e) => {
            if (e.key === 'Escape') setShowModal(false);
        };
        document.addEventListener('keydown', onKey);
        return () => document.removeEventListener('keydown', onKey);
    }, [showModal]);

    const {mutate: subscribe, isPending: subscribing} = useMutation({
        mutationFn: () => createAlert(id, user.id, startDate, endDate),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['userAlerts'] })
            toast.show('S\'ha subscrit correctament', 'success');
        },
        onError: (err) => {
            toast.show( `Error: ${err.message}`, 'error');
        }
    });

    return (<>
        <div className="bg-white rounded-md shadow-sm overflow-hidden hover:shadow-md transition-shadow w-full">
            <div className="h-28 flex items-center justify-center bg-white relative shadow-xl">
                <img
                    src={imageUrl}
                    alt={name}
                    className="max-h-full max-w-full object-contain"
                />
                {
                    isAuthenticated && user?.role === "ADMIN" && (
                        <a href={`/admin/products/${id}/view`}
                           className="btn btn-square btn-outline btn-sm absolute top-2 right-2">
                            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px">
                                <path
                                    d="M200-200h57l391-391-57-57-391 391v57Zm-80 80v-170l528-527q12-11 26.5-17t30.5-6q16 0 31 6t26 18l55 56q12 11 17.5 26t5.5 30q0 16-5.5 30.5T817-647L290-120H120Zm640-584-56-56 56 56Zm-141 85-28-29 57 57-29-28Z"/>
                            </svg>
                        </a>
                    )
                }
                {
                    !available && (
                        isAuthenticated && subscribed ? (
                            <span
                                    className="absolute top-2 left-2 p-1 rounded-b-box bg-green-500">
                                <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px"><path d="M80-560q0-100 44.5-183.5T244-882l47 64q-60 44-95.5 111T160-560H80Zm720 0q0-80-35.5-147T669-818l47-64q75 55 119.5 138.5T880-560h-80ZM160-200v-80h80v-280q0-83 50-147.5T420-792v-28q0-25 17.5-42.5T480-880q25 0 42.5 17.5T540-820v28q80 20 130 84.5T720-560v280h80v80H160Zm320-300Zm0 420q-33 0-56.5-23.5T400-160h160q0 33-23.5 56.5T480-80ZM320-280h320v-280q0-66-47-113t-113-47q-66 0-113 47t-47 113v280Z"/></svg>
                            </span>
                        ) : (
                            <button onClick={() => !isAuthenticated ? navigate("/login") : subscribe()} disabled={subscribing}
                                    className="btn btn-square btn-outline btn-sm absolute top-2 left-2 hover:bg-brand-primary">
                                <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px">
                                    <path d="M440-360h80v-80h80v-80h-80v-80h-80v80h-80v80h80v80ZM160-200v-80h80v-280q0-83 50-147.5T420-792v-28q0-25 17.5-42.5T480-880q25 0 42.5 17.5T540-820v28q80 20 130 84.5T720-560v280h80v80H160Zm320-300Zm0 420q-33 0-56.5-23.5T400-160h160q0 33-23.5 56.5T480-80ZM320-280h320v-280q0-66-47-113t-113-47q-66 0-113 47t-47 113v280Z"/>
                                </svg>
                            </button>
                        )
                    )
                }
            </div>

            <div className="p-2 bg-brand-secondary">
                <h3 className="font-semibold text-white mb-0 text-sm truncate">
                    {name}
                </h3>
                <p className="text-gray-300 text-xs mb-2 truncate">{category}</p>

                <div className="flex justify-between items-center">
                    <span className="font-bold text-brand-primary text-sm">
                        {price}
                    </span>

                    <div className="flex items-center text-sm font-medium text-gray-100">
                        <div className="w-8 flex items-center justify-center mr-4">
                            {showAvailability && available ? (
                                <button
                                    type="button"
                                    aria-label={`Add ${name} to cart`}
                                    className="p-1 bg-transparent hover:bg-white/10 rounded-full focus:outline-none"
                                    onClick={openSummary}
                                    disabled={loadingSerial}
                                >
                                    <svg xmlns="http://www.w3.org/2000/svg" className="w-6 h-6 text-gray-100"
                                         fill="none"
                                         viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                                        <path strokeLinecap="round" strokeLinejoin="round"
                                              d="M3 3h2l.4 2M7 13h10l4-8H5.4"/>
                                        <circle cx="7" cy="21" r="1"/>
                                        <circle cx="20" cy="21" r="1"/>
                                    </svg>
                                </button>
                            ) : (
                                <div className="w-6 h-6" aria-hidden="true"/>
                            )}
                        </div>

                        <span
                            className={`w-3 h-3 rounded-full mr-3 ${available ? 'bg-green-400' : 'bg-red-400'}`}/>

                        <span
                            className={`${available ? 'text-green-200' : 'text-red-200'} text-base font-semibold`}>
                            {available ? 'Available' : 'Rented'}
                        </span>
                    </div>
                </div>
            </div>
        </div>

        {/* Modal */}
        {showModal && (
            <div className="fixed inset-0 z-50 flex items-center justify-center">
                <button type="button" aria-label="Tancar resum" className="absolute inset-0 bg-black/50" onClick={() => setShowModal(false)}/>
                <div className="bg-white rounded-lg p-4 z-10 w-11/12 max-w-md">
                    <h4 className="text-lg font-semibold mb-2">Resum de la compra</h4>
                    <p className="text-sm mb-1">Producte: <strong>{name}</strong></p>
                    <p className="text-sm mb-1">Item (serial number): <strong>{selectedSerial ?? "—"}</strong></p>
                    <p className="text-sm mb-1">Preu per dia:{" "}<strong>{computedDailyPrice != null ? `${computedDailyPrice.toFixed(2)} €` : "—"}</strong></p>
                    <p className="text-sm mb-1">Dies: <strong>{computedDays ?? "—"}</strong></p>
                    <p className="text-sm mb-4">Preu total:{" "}<strong>{computedTotal != null ? `${computedTotal.toFixed(2)} €` : "—"}</strong></p>

                    <div className="flex justify-end gap-2">
                        <button onClick={() => setShowModal(false)} className="px-3 py-1 rounded border">Cancel·lar</button>
                        <button onClick={handleConfirm} className="px-3 py-1 rounded bg-brand-primary text-white">Confirmar</button>
                    </div>
                </div>
            </div>
        )}
    </>);
};

ProductCard.propTypes = {
    id: PropTypes.number.isRequired,
    imageUrl: PropTypes.string,
    category: PropTypes.string,
    name: PropTypes.string,
    price: PropTypes.string,
    dailyPrice: PropTypes.number,
    available: PropTypes.bool,
    showAvailability: PropTypes.bool,
    startDate: PropTypes.string,
    endDate: PropTypes.string,
    onConfirmAdd: PropTypes.func,
    subscribed: PropTypes.bool,
};

export default ProductCard;