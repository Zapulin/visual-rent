import {useEffect, useState} from "react";
import {getAllProducts} from "../services/productService";
import {getCategories} from "../services/categoryService";
import {isProductAvailable, createRental} from "../services/rentalService";
import { userHttp } from "../services/httpService";
import {useAuth} from "../components/AuthProvider";
import ProductCard from "../components/ProductCard";
import { toast } from '../components/Toast';

import noImage from '../assets/images/products/no-image.png';
import {useQuery} from "@tanstack/react-query";
import {getAlertsByUserAndInterval} from "../services/alertService";

function Catalog() {
    const [products, setProducts] = useState([]);
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [loading, setLoading] = useState(false);
    const [dateError, setDateError] = useState('');
    const [baseProducts, setBaseProducts] = useState([]);
    const [hasSearched, setHasSearched] = useState(false);

    const today = new Date().toLocaleDateString("en-CA");
    const { user } = useAuth();

    const {data: productsSubscribed} = useQuery({
        queryKey: ['userAlerts', user?.id, startDate, endDate],
        queryFn: async () => {
            if (!user?.id || !startDate || !endDate) return [];
            try {
                return await getAlertsByUserAndInterval(user.id, startDate, endDate);
            } catch (error) {
                console.error('Failed to fetch user alerts:', error);
                return [];
            }
        },
        enabled: !!user?.id && !!startDate && !!endDate,
        retry: false,
    });

    // Minimal handler for confirm add to cart to avoid undefined reference while other logic is in progress
    const handleConfirmAddToCart = async (productId, productName, startDate, endDate) => {
        const userId = user.id;
        const userEmail = user.email;

        const payload = {
            productId,
            userId,
            startDate,
            endDate
        };

        // Check user exists in user service before creating rental to provide clear feedback
        try {
            await userHttp.get(`/users/${userId}`);
        } catch (err) {
            const serverMsg = err?.response?.data?.message || `L'usuari ${userEmail} no existeix.`;
            toast.show(`No es pot crear la reserva: ${serverMsg}`, 'error');
            return;
        }

        try {
            await createRental(payload);
            toast.show('Reserva confirmada.', 'success');

            // refresh availability after creating rental
            if (startDate && endDate) {
                await onFilter();
            }
        } catch (err) {
            console.error('Error creating rental:', err, err.response?.data || err.message);
            const serverMsg = err?.response?.data?.message || err?.message;
            toast.show(`Error creant la reserva: ${serverMsg}`, 'error');
        }

    }

    const checkAvailabilityForProducts = async (adaptedProducts, qs, qe) => {
        if (!qs || !qe) return adaptedProducts;
        // Parallelize availability checks
        const checks = adaptedProducts.map(async (product) => {
                const available = await isProductAvailable(product.id, qs, qe);
                return {...product, available};
        });

        return await Promise.all(checks);
    }

    useEffect(() => {
        Promise.all([getAllProducts(), getCategories()])
            .then(([rawProducts, categories]) => {
                const categoryMap = {};
                for (const category of categories) {
                    categoryMap[category.id] = category.name;
                }

                const adaptedProducts = rawProducts.map(products => ({
                    id: products.id,
                    imageUrl: noImage,
                    category: categoryMap[products.categoryId] || "Sense categoria",
                    name: products.name,
                    price: `${products.dailyPrice} €/día`,
                    dailyPrice: products.dailyPrice,
                    available: true
                }));

                setBaseProducts(adaptedProducts);
                setProducts(adaptedProducts);
            })
            .catch(err => console.error("Error carregant catàleg:", err));
    }, []);

    const onFilter = async () => {
        // re-run availability check using current dates
        if (!startDate || !endDate) return; // nothing to do
        const dstart = startDate;
        const dend = endDate;
        // validations: start >= today, end >= start
        if (dstart < today) {
            setDateError("La data d'inici no pot ser anterior a avui");
            return;
        }
        if (dend < dstart) {
            setDateError("La data final no pot ser anterior a la data d'inici");
            return;
        }
        if (!dstart || !dend) {
            setDateError('Format dates dd/mm/yyyy');
            return;
        }
        setDateError('');
        setLoading(true);
        try {
            setHasSearched(true);
            const computed = await checkAvailabilityForProducts(baseProducts.map(p => ({...p, available: p.available})), dstart, dend);
            setProducts(computed);
        } catch (err) {
            console.error('Error checking availability:', err);
        } finally {
            setLoading(false);
        }
    }

    return (<div className="p-4">
        <h1 className="text-2xl font-bold mb-4">Catàleg de productes</h1>

        {!hasSearched && (
            <p className="text-gray-600 mb-4">Selecciona les dates al calendari i prem "Buscar" per comprovar la disponibilitat dels productes.</p>
        )}

        {/* Date filter */}
        <div className="flex items-end gap-3 mb-4">
            <div>
                <label htmlFor="catalog-start" className="block text-sm text-gray-700">Data d'inici</label>
                <input id="catalog-start" type="date" min={today} value={startDate} onChange={e => { setStartDate(e.target.value); setDateError(''); }} className="mt-1 px-2 py-1 border rounded" />
            </div>
            <div>
                <label htmlFor="catalog-end" className="block text-sm text-gray-700">Data final</label>
                <input id="catalog-end" type="date" min={startDate || today} value={endDate} onChange={e => { setEndDate(e.target.value); setDateError(''); }} className="mt-1 px-2 py-1 border rounded" />
            </div>
            <div>
                <button onClick={onFilter} className={`bg-brand-primary text-white px-4 py-2 rounded ${(!startDate || !endDate) ? 'opacity-50 cursor-not-allowed' : ''}`} disabled={loading || !startDate || !endDate}>
                    {loading ? 'Buscant...' : 'Buscar'}
                </button>
            </div>
        </div>

        {dateError && <p className="text-red-500 text-sm mb-4">{dateError}</p>}

        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-3 mt-6">
            {products.map(product => (<ProductCard key={product.id} {...product}
                                                   showAvailability={hasSearched}
                                                   startDate={startDate}
                                                   endDate={endDate}
                                                   onConfirmAdd={handleConfirmAddToCart}
                                                   subscribed={productsSubscribed?.some(sub => sub.productId === product.id)}
            />))}
        </div>

        {products.length === 0 && (<p className="text-gray-600 mt-4">No hi ha productes disponibles.</p>)}
    </div>);
}

export default Catalog;
