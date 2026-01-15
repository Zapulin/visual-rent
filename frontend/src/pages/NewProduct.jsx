import {useMutation} from "@tanstack/react-query";
import {useNavigate} from "react-router-dom";
import {createProduct} from "../services/productService";
import {toast} from "../components/Toast";
import {ProductForm} from "../components/ProductForm";

const NewProduct = () => {
    const navigate = useNavigate();

    const { mutate, isPending } = useMutation({
        mutationFn: createProduct,
        onSuccess: (data) => {
            toast.show("El producte s'ha creat correctament. ID: #" + data, 'success');
            navigate(`/admin/products/${data}/view`);
        },
        onError: (err) => {
            toast.show("Error creant el producte: " + err, 'error');
        }
    });

    return (
        <div className="flex-1 h-full bg-gray-100 p-8">
            <h1 className="text-4xl font-bold text-blue-600 mb-4">Alta Producte</h1>
            <div className="rounded-lg p-6">
                <ProductForm onSubmit={mutate} isPending={isPending} submitLabel="Crear" loadingLabel="Creant..."/>
            </div>
        </div>
    );
};

export default NewProduct;