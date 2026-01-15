import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {getProductItems} from "../services/productService";
import ProductItemForm from "./ProductItemForm";
import React from "react";
import {toast} from "./Toast";
import {createItem, updateItem} from "../services/itemService";
import PropTypes from "prop-types";

const EditProductItemsModal = ({productData}) => {
    const queryClient = useQueryClient();

    const {data, isLoading} = useQuery({
        queryKey: ['productItems', productData?.id],
        queryFn: () => getProductItems(productData.id),
        enabled: !!productData?.id,
    });

    const { mutate: mutateCreate, isPending } = useMutation({
        mutationFn: (data) => createItem(productData.id, data.serialNumber),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['productItems', productData?.id] })
        },
        onError: (err) => {
            toast.show("Error registrant article: " + err, 'error');
        }
    });

    const { mutate: mutateUpdate, isPending: isPendingUpdate } = useMutation({
        mutationFn: ({serialNumber, status}) => updateItem(serialNumber, status === 'OPERATIONAL'),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['productItems', productData?.id] })
        },
        onError: (err) => {
            toast.show("Error registrant article: " + err, 'error');
        }
    });

    const renderProductList = () => {
        if (isLoading) {
            return <div className="text-center">Carregant producte...</div>;
        }

        if (data && data.length > 0) {
            return data.map(item => (
                <ProductItemForm
                    initialData={item}
                    key={item.serialNumber}
                    isDeletable={true}
                    readOnlySerial={true}
                    onSave={mutateUpdate}
                    isPending={isPendingUpdate}
                />
            ));
        }

        return <div className="text-center">No hi ha articles per a aquest producte.</div>;
    };

    return (
        <dialog id={`items_modal_${productData?.id}`} className="modal">
            <div className="modal-box max-w-xl">
                <h3 className="font-bold text-lg">Articles pel producte: {productData?.name}</h3>
                <div className="py-4">

                    {renderProductList()}

                    <div className="mt-4">
                        <p>Nou article:</p>
                        <ProductItemForm initialData={{}}
                                         isDeletable={false}
                                         readOnlyStatus={true}
                                         saveLabel={"Crear"}
                                         onSave={mutateCreate} isPending={isPending} />
                    </div>
                </div>
                <div className="modal-action">
                    <form method="dialog">
                        <button className="btn">Tanca</button>
                    </form>
                </div>
            </div>
        </dialog>
    );
}

EditProductItemsModal.propTypes = {
    productData: PropTypes.shape({
        id: PropTypes.number,
        name: PropTypes.string,
    }),
};

export default EditProductItemsModal;