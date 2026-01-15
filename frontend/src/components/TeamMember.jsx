import React from 'react';

const TeamMember = ({ name, role, description, imageUrl }) => {
    return (
        <div className="bg-brand-secondary rounded-lg shadow-md p-6 text-center hover:shadow-lg transition-shadow">
            <div className="mb-4 flex justify-center">
                <img 
                    src={imageUrl} 
                    alt={`${name} - ${role}`}
                    className="w-32 h-32 rounded-full object-cover border-4 border-brand-primary shadow-lg"
                />
            </div>
            <div>
                <h3 className="text-xl font-bold text-white mb-2">{name}</h3>
                <p className="text-brand-primary font-medium mb-3">{role}</p>
                <p className="text-gray-300">{description}</p>
            </div>
        </div>
    );
};

export default TeamMember;