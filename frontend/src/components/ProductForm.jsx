import React, {useMemo, useState} from 'react';
import PropTypes from 'prop-types';
import {useQuery} from "@tanstack/react-query";
import {useNavigate} from "react-router-dom";
import {getCategories} from "../services/categoryService";
import {FormSection} from "./FormSection";

export const ProductForm = ({
                                initialValues = {},
                                onSubmit,
                                isPending,
                                submitLabel,
                                loadingLabel,
                                requireDirty = false
                            }) => {
    const navigate = useNavigate();

    const [nom, setNom] = useState(initialValues.name || '');
    const [descripcio, setDescripcio] = useState(initialValues.description || '');
    const [marca, setMarca] = useState(initialValues.brand || '');
    const [model, setModel] = useState(initialValues.model || '');
    const [preu, setPreu] = useState(initialValues.dailyPrice || '');

    const [categoria, setCategoria] = useState(initialValues.categoryId || 0);
    const [subcategoria, setSubcategoria] = useState(initialValues.subCategoryId || 0);

    const {data: categoriesData, isLoading: isCategoriesLoading} = useQuery({
        queryKey: ['categories'],
        queryFn: () => getCategories(null)
    });

    const {data: subcategoriesData, isLoading: isSubcategoriesLoading} = useQuery({
        queryKey: ['subcategories', categoria],
        queryFn: () => getCategories(categoria),
        enabled: !!categoria
    });

    const isDirty = useMemo(() => {
        if (!requireDirty) return true;

        return (
            nom !== (initialValues.name || '') ||
            descripcio !== (initialValues.description || '') ||
            marca !== (initialValues.brand || '') ||
            model !== (initialValues.model || '') ||
            String(preu) !== String(initialValues.dailyPrice || '') ||
            categoria !== (initialValues.categoryId || 0) ||
            subcategoria !== (initialValues.subCategoryId || 0)
        );
    }, [nom, descripcio, marca, model, preu, categoria, subcategoria, initialValues, requireDirty]);

    const handleSubmit = (e) => {
        e.preventDefault();
        const finalCategoryId = subcategoria || categoria;

        onSubmit({
            name: nom,
            description: descripcio,
            dailyPrice: preu || 0,
            model: model,
            brand: marca,
            categoryId: finalCategoryId
        });
    };

    return (
        <form onSubmit={handleSubmit} className="space-y-12">
            <FormSection title="Informació del producte"
                         description="Introdueix la informació del producte referent a l'anunci que es publicarà al catàleg.">
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="productName">
                        <strong className="label-text">Nom</strong>
                    </label>
                    <input type="text"
                           id="productName"
                           placeholder="Nom del producte"
                           className="input input-bordered w-full max-w-xs"
                           value={nom}
                           onChange={(e) => setNom(e.target.value)}
                           required
                    />
                </div>
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="productDescription">
                        <strong className="label-text">Descripció</strong>
                    </label>
                    <textarea id="productDescription"
                              className="textarea textarea-bordered h-24"
                              placeholder="Descripció del producte"
                              value={descripcio}
                              onChange={(e) => setDescripcio(e.target.value)}
                              required
                    ></textarea>
                </div>
            </FormSection>

            <FormSection title="Classificació del producte"
                         description="Introdueix la informació referent a la classificació del producte a publicar.">
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="productBrand">
                        <strong className="label-text">Marca</strong>
                    </label>
                    <input id="productBrand"
                           type="text"
                           placeholder="Marca del producte"
                           className="input input-bordered w-full max-w-xs"
                           value={marca}
                           onChange={(e) => setMarca(e.target.value)}
                           required
                    />
                </div>
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="productModel">
                        <strong className="label-text">Model</strong>
                    </label>
                    <input id="productModel"
                           type="text" placeholder="Model del producte"
                           className="input input-bordered w-full max-w-xs"
                           value={model}
                           onChange={(e) => setModel(e.target.value)}
                           required
                    />
                </div>
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="categoriaSelect">
                        <strong className="label-text">Categoria</strong>
                    </label>
                    <select id="categoriaSelect"
                            className="select select-bordered"
                            name="categoria"
                            value={categoria}
                            onChange={(e) => {
                                setCategoria(parseInt(e.target.value, 10) || 0);
                                setSubcategoria(0);
                            }}
                            required
                            data-testid="categoria-select"
                    >
                        <option value={0} disabled>Sel.lecciona categoria</option>
                        {isCategoriesLoading ? (
                            <option value={0} disabled>Carregant...</option>
                        ) : categoriesData?.map((cat) => (
                            <option key={cat.id} value={cat.id}>{cat.name}</option>
                        ))}
                    </select>
                </div>
                {!!categoria && subcategoriesData?.length > 0 && (
                    <div className="form-control w-full max-w-xs">
                        <label className="label" htmlFor="subcategoriaSelect" data-testid="subcategoria-label">
                            <strong className="label-text">Subcategoria</strong>
                        </label>
                        <select className="select select-bordered"
                                id="subcategoriaSelect"
                                value={subcategoria}
                                name="subcategoria"
                                data-testid="subcategoria-select"
                                onChange={(e) => setSubcategoria(parseInt(e.target.value, 10) || 0)}
                                required
                        >
                            <option value={0} disabled>Sel.lecciona subcategoria</option>
                            {isSubcategoriesLoading ? (
                                <option value={0} disabled>Carregant...</option>
                            ) : subcategoriesData?.map((cat) => (
                                <option key={cat.id} value={cat.id}>{cat.name}</option>
                            ))}
                        </select>
                    </div>
                )}
            </FormSection>

            <FormSection title="Preu del lloguer"
                         description="Informació sobre el lloguer del producte que s'anunciarà.">
                <div className="form-control w-full max-w-xs">
                    <label className="label" htmlFor="productPrice" data-testid="product-price-label">
                        <strong className="label-text">Preu per dia</strong>
                    </label>
                    <div className="input-group">
                        <input type="number" step="0.01" min="0" placeholder="0.00"
                               id="productPrice"
                               className="input input-bordered w-full"
                               value={preu}
                               required
                               onChange={(e) => setPreu(e.target.value)}
                        />
                        <span>€</span>
                    </div>
                </div>
            </FormSection>

            <div className="mt-12 pt-6 border-t border-gray-200 flex justify-end gap-4">
                <button type="button" className="btn btn-ghost" onClick={() => navigate(-1)}
                        disabled={isPending} data-testid="cancel-button">
                    Tornar
                </button>
                <button type="submit" className="btn btn-primary" disabled={isPending || !isDirty}
                        data-testid="submit-button">
                    {isPending ? (
                        <><span className="loading loading-spinner loading-xs"></span> {loadingLabel}</>
                    ) : (
                        submitLabel
                    )}
                </button>
            </div>
        </form>
    );
};

ProductForm.propTypes = {
    initialValues: PropTypes.shape({
        name: PropTypes.string,
        description: PropTypes.string,
        brand: PropTypes.string,
        model: PropTypes.string,
        dailyPrice: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
        categoryId: PropTypes.number,
        subCategoryId: PropTypes.number
    }),
    onSubmit: PropTypes.func.isRequired,
    isPending: PropTypes.bool,
    submitLabel: PropTypes.string,
    loadingLabel: PropTypes.string,
    requireDirty: PropTypes.bool
};

export default ProductForm;
