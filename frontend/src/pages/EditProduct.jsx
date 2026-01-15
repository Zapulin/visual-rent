import React, { useMemo } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useNavigate, useParams } from "react-router-dom";
import { readProduct, updateProduct } from "../services/productService";
import { readCategory } from "../services/categoryService";
import { toast } from "../components/Toast";
import { ProductForm } from "../components/ProductForm";

const EditProduct = () => {
    const navigate = useNavigate();
    const params = useParams();
    const queryClient = useQueryClient();

    const productId = params["productId"] || 0;

    if (!productId) {
        toast.show("Error: no s'ha pogut recuperar el producte a editar.", "error");
        navigate("/");
    }

    const {
        data: productData,
        isLoading: isProductLoading,
        error: isProductError,
    } = useQuery({
        queryKey: ["producte", productId],
        queryFn: () => readProduct(productId),
        refetchOnWindowFocus: false,
        refetchOnReconnect: false,
        refetchOnMount: false,
    });

    const { data: selectedCategoryData, isLoading: isCatLoading } = useQuery({
        queryKey: ["category", productData?.categoryId],
        queryFn: () => readCategory(productData.categoryId),
        enabled: !!productData?.categoryId,
    });

    const { mutate, isPending } = useMutation({
        mutationFn: (data) => updateProduct(productId, data),
        mutationKey: ["producte", productId],
        onSuccess: (data) => {
            toast.show(`El producte s'ha editat correctament. ID: #${data}`, "success");
            queryClient.invalidateQueries({ queryKey: ["producte", productId] });
            navigate(`/admin/products/${productId}/view`);
        },
        onError: (err) => {
            toast.show("Error editant el producte: " + err, "error");
        },
    });

    const initialValues = useMemo(() => {
        if (!productData || !selectedCategoryData) return {};

        const hasParent = !!selectedCategoryData.parentId;

        return {
            name: productData.name,
            description: productData.description,
            brand: productData.brand,
            model: productData.model,
            dailyPrice: productData.dailyPrice,
            categoryId: hasParent ? selectedCategoryData.parentId : selectedCategoryData.id,
            subCategoryId: hasParent ? selectedCategoryData.id : 0,
        };
    }, [productData, selectedCategoryData]);

    const isLoading = isProductLoading || isCatLoading;

    return (
        <div className="flex-1 h-full bg-gray-100 p-8">
            <h1 className="text-4xl font-bold text-blue-600 mb-4">Editar Producte #{productId}</h1>
            <div className="rounded-lg p-6 mt-6 bg-white shadow">
                {isLoading && !isProductError ? (
                    <div className="text-center">Carregant producte...</div>
                ) : (
                    <ProductForm
                        key={productData?.id || "new"}
                        initialValues={initialValues}
                        onSubmit={mutate}
                        isPending={isPending}
                        submitLabel="Editar"
                        loadingLabel="Editant..."
                        requireDirty={true}
                    />
                )}
            </div>
        </div>
    );
};

export default EditProduct;
