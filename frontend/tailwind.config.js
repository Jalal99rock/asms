/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/**/*.{js,ts,jsx,tsx,mdx}'],
  theme: {
    extend: {
      colors: {
        paper: '#FAF8F3',
        ink: {
          DEFAULT: '#1C2333',
          50: '#F3F4F6',
          100: '#E4E6EA',
          300: '#9AA1B0',
          500: '#4B5468',
          700: '#2A3145',
          900: '#1C2333',
        },
        gold: {
          DEFAULT: '#B8863E',
          50: '#FBF4E7',
          100: '#F3E1BB',
          400: '#C89B3C',
          600: '#9C6E27',
        },
        rule: '#DED7C6',
        success: '#3F7D5C',
        danger: '#A8432F',
      },
      fontFamily: {
        display: ['"Source Serif 4"', 'Georgia', 'serif'],
        body: ['Inter', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        card: '0 1px 2px rgba(28,35,51,0.06), 0 1px 0 rgba(28,35,51,0.04)',
      },
    },
  },
  plugins: [],
};
