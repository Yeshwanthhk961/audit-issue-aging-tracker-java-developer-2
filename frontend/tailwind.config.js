/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        primary: { DEFAULT: '#1B4F8A', light: '#2563EB', dark: '#1e3a5f' },
        surface: { DEFAULT: '#0f172a', card: '#1e293b', border: '#334155' },
        accent:  { DEFAULT: '#3B82F6', glow: '#60A5FA' },
      },
      fontFamily: { sans: ['Inter', 'Arial', 'sans-serif'] },
    }
  },
  plugins: []
}
