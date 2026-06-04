/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: 'var(--p-primary-color)',
        'primary-inverse': 'var(--p-primary-contrast-color)',
        'primary-hover': 'var(--p-primary-hover-color)',
        'surface-ground': 'var(--p-surface-0)',
        'surface-section': 'var(--p-surface-0)',
        'surface-card': 'var(--p-surface-0)',
        'surface-overlay': 'var(--p-surface-0)',
        'surface-border': 'var(--p-surface-200)',
      }
    },
  },
  plugins: [],
}
