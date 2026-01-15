/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{js,jsx,ts,tsx}",
    "./public/index.html"
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          primary: '#00FFF0',
          secondary: '#0A0B30',
          light: '#E6FFFD',
          dark: '#070820',
        },
      },
    },
  },
  daisyui: {
      themes: ["light"],
  },
  plugins: [
    require('@tailwindcss/aspect-ratio'),
    require("daisyui"),
  ],
}

