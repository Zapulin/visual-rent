import React from "react";
import PropTypes from "prop-types";

export const FormSection = ({title, description, children}) => {
    return (
        <div className="md:grid md:grid-cols-3 md:gap-6 sm:mt-5">
            <div className="md:col">
                <div className="px-4 sm:px-0">
                    <h3 className="text-lg font-medium leading-6 text-gray-900">
                        {title}
                    </h3>
                    <p className="mt-1 text-sm text-gray-600">
                        {description}
                    </p>
                </div>
            </div>
            <div className="mt-5 md:mt-0 md:col-span-2">
                <div className="shadow px-4 py-5 bg-white space-y-6 sm:p-6">
                    {children}
                </div>
            </div>
        </div>
    )
}

FormSection.propTypes = {
    title: PropTypes.string,
    description: PropTypes.string,
    children: PropTypes.node,
};

export default FormSection;
