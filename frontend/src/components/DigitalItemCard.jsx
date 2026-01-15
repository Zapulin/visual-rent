import React from 'react';
import PropTypes from 'prop-types';
import defaultMapImage from '../assets/images/digitalItem/google_map.jpg';
import defaultImage from '../assets/images/digitalItem/default_image.jpg';

const DigitalItemCard = ({ item }) => {
  let blurClass = '';
  let overlay = null;
  if (item.status === 'REVIEW_PENDING') {
    blurClass = 'filter blur-sm';
    overlay = (
      <div className="absolute inset-0 flex items-center justify-center bg-blue-700 bg-opacity-60 z-20">
        <span className="text-white font-semibold text-center text-base px-4">Contingut en revisio</span>
      </div>
    );
  } else if (item.status === 'NOT_AVAILABLE') {
    blurClass = 'filter blur-sm';
    overlay = (
      <div className="absolute inset-0 flex items-center justify-center bg-red-700 bg-opacity-70 z-20">
        <span className="text-white font-semibold text-center text-base px-4">El contingut ha estat eliminat per incompliment de les nostres polítiques</span>
      </div>
    );
  }
  return (
    <div className="bg-white border border-blue-100 shadow-sm hover:shadow-lg transition-shadow rounded-xl overflow-hidden flex flex-col relative">
      <div className="w-full h-56 bg-gradient-to-br from-blue-50 to-blue-100 flex items-center justify-center relative">
        <img
          src={defaultImage}
          alt="Digital Item"
          className={`object-cover w-full h-full max-h-56 rounded-t-xl ${blurClass}`}
        />
        {overlay}
      </div>
      <div className={`flex items-center justify-between border-t px-4 py-2 bg-gray-50 relative ${blurClass}`}>
        <div className="flex flex-col gap-1 flex-1 min-w-0">
          <h3 className="font-semibold text-lg text-gray-800 mb-1 truncate">{item.description}</h3>
          <a href={item.link} className="text-blue-600 underline break-all text-sm hover:text-blue-800" target="_blank" rel="noopener noreferrer">
            {item.link}
          </a>
        </div>
        <div className="relative group ml-4">
          <img
            src={defaultMapImage}
            alt="Map"
            className="w-24 h-16 object-cover rounded-lg border border-blue-200 cursor-pointer"
          />
          <div className="absolute left-1/2 -translate-x-1/2 bottom-full mb-2 hidden group-hover:flex flex-col items-center z-10">
            <div className="bg-gray-900 text-white text-xs rounded px-3 py-1 shadow-lg whitespace-nowrap">
              Lat: {item.lat} <br /> Lon: {item.lon}
            </div>
            <div className="w-3 h-3 bg-gray-900 rotate-45 -mt-1"></div>
          </div>
        </div>
      </div>
    </div>
  );
};

DigitalItemCard.propTypes = {
  item: PropTypes.shape({
    status: PropTypes.string,
    description: PropTypes.string,
    link: PropTypes.string,
    lat: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
    lon: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
  }).isRequired,
};

export default DigitalItemCard;
