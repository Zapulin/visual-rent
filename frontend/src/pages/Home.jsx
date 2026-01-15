import React from 'react';
import { Link } from 'react-router-dom';
import { featuredProducts, categories } from '../data/mockData';
import ProductCard from '../components/ProductCard';
import CategoryCard from '../components/CategoryCard';

const Home = () => {
    return (
        <div className="flex-1 h-full bg-brand-light/5">
            {/* Hero Section */}
            <div className="bg-gray-800 text-white py-16">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="text-center">
                        <h1 className="text-4xl font-bold mb-4 text-brand-primary">
                            Don't use GoPro be a pro!
                        </h1>
                        <p className="text-xl mb-8 text-white">
                            Creacions sense límits a l'abast de tothom
                        </p>
                        <Link 
                            to="/products" 
                            className="bg-brand-primary text-brand-secondary px-8 py-3 rounded-lg font-semibold hover:bg-brand-light transition-colors"
                        >
                            Consulta el nostra cataleg
                        </Link>
                    </div>
                </div>
            </div>

            {/* Categories Section */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
                <h2 className="text-2xl font-bold text-brand-secondary mb-6">Cerca per categoria</h2>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    {categories.map((category) => (
                        <CategoryCard key={category.name} category={category} />
                    ))}
                </div>
            </div>

            {/* Featured Products Section */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
                <h2 className="text-2xl font-bold text-brand-secondary mb-6">Productes destacats</h2>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
                    {featuredProducts.map((product) => (
                        <ProductCard key={product.id} {...product} />
                    ))}
                </div>
            </div>

            {/* Call to Action Section */}
            <div className="bg-gray-800 text-white py-16">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
                    <h2 className="text-3xl font-bold mb-4 text-brand-primary">
                        Preparat per començar alquilar?
                    </h2>
                    <p className="text-gray-300 mb-8 max-w-2xl mx-auto">
                        Uneix-te a la nostra comunitat d'entusiastes de l'entreteniment i accedeix als últims llançaments.
                        Sense compromisos a llarg termini, només entreteniment pur.
                    </p>
                    <Link 
                        to="/register" 
                        className="bg-brand-primary text-brand-secondary px-8 py-3 rounded-lg font-semibold hover:bg-brand-light transition-colors"
                    >
                        Registrat ara
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default Home;