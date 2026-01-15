import React from 'react';
import TeamMember from '../components/TeamMember';
import danielImage from '../assets/images/team/Daniel.jpg';
import davidImage from '../assets/images/team/David.jpg';
import gerardImage from '../assets/images/team/Gerard.jpg';
import joseImage from '../assets/images/team/Jose.jpg';
import marioImage from '../assets/images/team/Mario.png';
import pauImage from '../assets/images/team/Pau.jpg';
import zakariaImage from '../assets/images/team/Zakaria.jpg';

const About = () => {
    const teamMembers = [
        {
            name: "Mario Zappulla",
            role: "Desenvolupador Full Stack",
            description: "Desenvolupador full-stack, centrat en optimitzar processos i oferir solucions escalables.",
            imageUrl: marioImage
        },
        {
            name: "Gerard Ayter",
            role: "Desenvolupador Backend",
            description: "Especialista en gestió de bases de dades i lògica del costat servidor.",
            imageUrl: gerardImage
        },
        {
            name: "Daniel Tondo",
            role: "Enginyer DevOps",
            description: "Garantint un desplegament fluid i una gestió eficient de la infraestructura.",
            imageUrl: danielImage
        },
        {
            name: "David Ferrús",
            role: "Desenvolupador Frontend",
            description: "Apasionat per crear interfícies d’usuari intuïtives i accessibles.",
            imageUrl: davidImage
        },
        {
            name: "Jose Torres",
            role: "Desenvolupador Backend",
            description: "Desenvolupador backend apassionat pels serveis escalables.",
            imageUrl: joseImage
        },
        {
            name: "Pau Subirà",
            role: "Enginyer DevOps",
            description: "Especialista en desenvolupament d’APIs i lògica empresarial.",
            imageUrl: pauImage
        },
        {
            name: "Zakaria Akarouch",
            role: "Desenvolupador Full Stack",
            description: "Desenvolupador full-stack, centrat en documentar i garantir la qualitat del codi.",
            imageUrl: zakariaImage
        }
    ];

    return (
        <div className="flex-1 bg-brand-light/5 p-8">
            <div className="max-w-7xl mx-auto">
                <h1 className="text-2xl font-bold text-brand-secondary mb-6">Qui Som</h1>
                
                {/* Company Description */}
                <div className="bg-brand-secondary rounded-lg shadow-md p-6 mb-8">
                    <p className="text-white text-lg mb-4">
                        Som una empresa compromesa amb la innovació i l'excel·lència en el comerç electrònic. 
                        El nostre equip està format per professionals apassionats que treballen per oferir 
                        la millor experiència als nostres clients.
                    </p>
                    <p className="text-white text-lg">
                        La nostra missió és simplificar el procés de compra en línia mentre mantenim 
                        els més alts estàndards de qualitat i servei al client.
                    </p>
                </div>

                {/* Team Section */}
                <h2 className="text-2xl font-bold text-brand-secondary mb-6">El Nostre Equip</h2>
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                    {teamMembers.map((member, index) => (
                        <TeamMember 
                            key={index}
                            name={member.name}
                            role={member.role}
                            description={member.description}
                            imageUrl={member.imageUrl}
                        />
                    ))}
                </div>

                {/* Values Section */}
                <div className="mt-12">
                    <h2 className="text-2xl font-bold text-brand-secondary mb-6">Els Nostres Valors</h2>
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                        <div className="bg-brand-secondary rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
                            <h3 className="text-xl font-bold text-brand-primary mb-3">Innovació</h3>
                            <p className="text-white">Busquem constantment noves maneres de millorar i créixer.</p>
                        </div>
                        <div className="bg-brand-secondary rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
                            <h3 className="text-xl font-bold text-brand-primary mb-3">Qualitat</h3>
                            <p className="text-white">Mantenim els més alts estàndards en tot el que fem.</p>
                        </div>
                        <div className="bg-brand-secondary rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
                            <h3 className="text-xl font-bold text-brand-primary mb-3">Confiança</h3>
                            <p className="text-white">Construïm relacions sòlides basades en la transparència.</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default About;
