import React, { useEffect, useState, useMemo } from "react";
import PropTypes from "prop-types";

export default function ProductItemForm({
                                            initialData = { serialNumber: '', status: 'OPERATIONAL' }, // Grouped props are cleaner
                                            onSave,
                                            saveLabel = "Guardar",
                                            isLoading = false,
                                            readOnlySerial = false,
                                            readOnlyStatus = false,
                                        }) {
    const [serialNumber, setSerialNumber] = useState(initialData.serialNumber);
    const [status, setStatus] = useState(initialData.status);

    useEffect(() => {
        setSerialNumber(initialData.serialNumber || '');
        setStatus(initialData.status ?? 'OPERATIONAL');
    }, [initialData]);

    const isDirty = useMemo(() => {
        const initialSerial = initialData.serialNumber || '';
        const initialOp = initialData.status ?? 'OPERATIONAL';
        return serialNumber !== initialSerial || status !== initialOp;
    }, [serialNumber, status, initialData]);

    const handleSubmit = (e) => {
        e.preventDefault();
        if (!onSave) return;
        onSave({
            serialNumber,
            status
        });
    };

    return (
        <form onSubmit={handleSubmit} className="flex gap-2 items-end p-2 border rounded-md bg-white shadow-sm mt-2">
            <div className="form-control w-full max-w-xs">
                <label className="label py-1" htmlFor={"numeroSerie"}><span className="label-text text-xs">Numero de serie</span></label>
                <input
                    id={"numeroSerie"}
                    type="text"
                    placeholder="Ex: Canon-123-222"
                    className="input input-bordered input-sm w-full"
                    value={serialNumber}
                    onChange={(e) => !readOnlySerial && setSerialNumber(e.target.value)}
                    required
                    disabled={readOnlySerial || isLoading}
                />
            </div>
            <div className="form-control w-40">
                <label className="label py-1" htmlFor={"estatSelect"}><span className="label-text text-xs">Estat</span></label>
                <select
                    id={"estatSelect"}
                    className="select select-bordered select-sm"
                    value={status}
                    onChange={(e) => !readOnlyStatus && setStatus(e.target.value)}
                    disabled={readOnlyStatus || isLoading}
                >
                    <option value="OPERATIONAL">Operacional</option>
                    <option value="NON_OPERATIONAL">No operacional</option>
                </select>
            </div>
            <div className="flex gap-2 ml-auto">
                <button
                    type="submit"
                    className="btn btn-primary btn-sm"
                    disabled={!isDirty || isLoading}
                >
                    {isLoading ? "..." : saveLabel}
                </button>
            </div>
        </form>
    );
}

ProductItemForm.propTypes = {
    initialData: PropTypes.shape({
        serialNumber: PropTypes.string,
        status: PropTypes.string,
    }),
    onSave: PropTypes.func,
    saveLabel: PropTypes.string,
    isLoading: PropTypes.bool,
    readOnlySerial: PropTypes.bool,
    readOnlyStatus: PropTypes.bool,
};
