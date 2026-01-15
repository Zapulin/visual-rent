// Import images
import cameraImage from '../assets/images/products/camera.jpg';
import microImage from '../assets/images/products/micro.jpg';
import videoImage from '../assets/images/products/video.webp';
import trajeImage from '../assets/images/products/traje.jpg';

export const featuredProducts = [
    {
        id: 1,
        name: "Camara Cannon EOS 2000D",
        category: "Fotografia",
        imageUrl: cameraImage,
        price: "4.99€/day",
        available: true
    },
    {
        id: 2,
        name: "Micro Sony Alpha 7C",
        category: "Audio",
        imageUrl: microImage,
        price: "3.99€/day",
        available: true
    },
    {
        id: 3,
        name: "Videocamara Sony AX53",
        category: "Video",
        imageUrl: videoImage,
        price: "2.99€/day",
        available: false
    },
    {
        id: 4,
        name: "Traje Chroma",
        category: "Cinema",
        imageUrl: trajeImage,
        price: "4.99€/day",
        available: true
    }
];

export const categories = [
    {
        id: 1,
        name: "Fotografia",
        icon: "📸", 
        count: 45,
        slug: "fotografia"
    },
    {
        id: 2,
        name: "Video", 
        icon: "🎥", 
        count: 68,
        slug: "video"
    },
    {
        id: 3,
        name: "Àudio", 
        icon: "🎙️", 
        count: 37,
        slug: "audio"
    },
    {
        id: 4,
        name: "Cinema", 
        icon: "🎬", 
        count: 52,
        slug: "cinema"
    }
];