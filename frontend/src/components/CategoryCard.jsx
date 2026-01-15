import React from 'react';
import { Link } from 'react-router-dom';

const CategoryCard = ({ category }) => {
    return (
        <Link 
            to={`/category/${category.slug}`}
            className="bg-white rounded-lg shadow-md p-6 text-center hover:shadow-lg transition-shadow"
        >
            <span className="text-4xl mb-2 block">{category.icon}</span>
            <h3 className="text-lg font-semibold text-gray-800 mb-1">
                {category.name}
            </h3>
            <p className="text-gray-500">{category.count} items</p>
        </Link>
    );
};

export default CategoryCard;