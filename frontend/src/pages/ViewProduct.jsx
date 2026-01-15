import React, {useMemo} from 'react';
import {useMutation, useQuery} from "@tanstack/react-query";
import {useNavigate, useParams} from "react-router-dom";
import {deleteProduct, getProductItems, readProduct} from "../services/productService";
import {readCategory} from "../services/categoryService";
import {toast} from "../components/Toast";
import FormSection from "../components/FormSection";
import EditProductItemsModal from "../components/EditProductItemsModal";

const ViewProduct = () => {
    const navigate = useNavigate();
    const params = useParams();

    const productId = params['productId'] || 0;
    if (!productId) {
        toast.show("Error: no s'ha pogut recuperar el producte a editar.", 'error');
        navigate('/');
    }

    const {data: productData, isLoading: isProductLoading, error: isProductError} = useQuery({
        queryKey: ['producte', productId],
        queryFn: () => readProduct(productId),
        refetchOnWindowFocus: false,
        refetchOnReconnect: false,
        refetchOnMount: false,
        enabled: !!productId,
    });

    const {data: chosenCategoryData, isLoading: loadingCategory} = useQuery({
        queryKey: ['category', productData?.categoryId],
        queryFn: () => readCategory(productData.categoryId),
        enabled: !!productData?.categoryId,
    });

    const {data: parentCategoryData, isLoading: loadingParentCategory} = useQuery({
        queryKey: ['category', chosenCategoryData?.parentId],
        queryFn: () => readCategory(chosenCategoryData.parentId),
        enabled: !!chosenCategoryData?.parentId,
    });

    const {data: productItems} = useQuery({
        queryKey: ['productItems', productData?.id],
        queryFn: () => getProductItems(productData.id),
        enabled: !!productData?.id,
    });

    const categoria = useMemo(() => {
        if (loadingCategory || loadingParentCategory) return 'Carregant...';
        if (!chosenCategoryData) return null;

        return parentCategoryData?.name || chosenCategoryData.name;
    }, [chosenCategoryData, parentCategoryData, loadingCategory, loadingParentCategory])

    const subcategoria = useMemo(() => {
        if (loadingCategory || loadingParentCategory) return 'Carregant...';
        if (!parentCategoryData) return null;

        return chosenCategoryData.name;
    }, [chosenCategoryData, parentCategoryData, loadingCategory, loadingParentCategory])

    const {mutate, isPending} = useMutation({
        mutationFn: () => deleteProduct(productId),
        onSuccess: () => {
            toast.show("El producte s'ha esborrat correctament.", 'success');
            navigate('/products');
        },
        onError: (err) => {
            toast.show("Error esborrant el producte: " + err, 'error');
        }
    });

    const handleDelete = () => {
        if (!window.confirm("Estàs segur que vols esborrar aquest producte?")) {
            return
        }
        mutate()
    }

    const renderContent = () => {
        if (isProductLoading) {
            return <div className="text-center">Carregant producte...</div>;
        }

        if (isProductError || !productData) {
            return (
                <div className="text-center text-red-500">
                    Error carregant el producte: {isProductError?.toString()}
                </div>
            );
        }

        return (
            <>
                <EditProductItemsModal productData={productData}/>
                <div className="text-right mb-4">
                    <ul className="menu bg-base-100 lg:menu-horizontal rounded-box">
                        <li>
                            <button onClick={() => document.getElementById(`items_modal_${productId}`).showModal()}>
                                Gestionar articles<span className="ml-2 badge badge-sm">{productItems?.length}</span>
                            </button>
                        </li>
                        <li className="ml-2">
                            <button onClick={() => navigate(`/admin/products/${productId}/edit`)}>
                                Editar
                            </button>
                        </li>
                        <li className="ml-2">
                            <button className="bg-red-400 hover:bg-red-500" onClick={handleDelete}>
                                {isPending ? (
                                    <span className="loading loading-spinner loading-xs" aria-label="loading"></span>
                                ) : (
                                    'Eliminar'
                                )}
                            </button>
                        </li>
                    </ul>
                </div>

                <FormSection title="Informació del producte">
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Nom</strong>
                        </div>
                        <span className={"ml-1"}>{productData.name}</span>
                    </div>
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Descripció</strong>
                        </div>
                        <span className={"ml-1"}>{productData.description}</span>
                    </div>
                </FormSection>

                <FormSection title="Classificació del producte">
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Marca</strong>
                        </div>
                        <span className={"ml-1"}>{productData.brand}</span>
                    </div>
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Model</strong>
                        </div>
                        <span className={"ml-1"}>{productData.model}</span>
                    </div>
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Categoria</strong>
                        </div>
                        <span className={"ml-1"}>{categoria}</span>
                    </div>
                    {subcategoria && (
                        <div className="form-control w-full max-w-xs">
                            <div className="label">
                                <strong className="label-text">Subcategoria</strong>
                            </div>
                            <span className={"ml-1"}>{subcategoria}</span>
                        </div>
                    )}
                </FormSection>

                <FormSection title="Preu del lloguer">
                    <div className="form-control w-full max-w-xs">
                        <div className="label">
                            <strong className="label-text">Preu per dia</strong>
                        </div>
                        <div className="input-group ml-1">
                            <span>{productData.dailyPrice}</span>
                            <span>€</span>
                        </div>
                    </div>
                </FormSection>
            </>
        );
    };

    return (
        <div className="flex-1 h-full bg-gray-100 p-8">
            <h1 className="text-4xl font-bold text-blue-600 mb-4">Editar Producte #{productId}</h1>
            <div className=" rounded-lg px-6">
                {renderContent()}
            </div>
        </div>
    );
};

export default ViewProduct;
