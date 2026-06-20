module.exports = {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        ink: {
          50: '#f8fafc',
          100: '#e2e8f0',
          200: '#cbd5e1',
          300: '#94a3b8',
          400: '#64748b',
          500: '#334155',
          600: '#1e293b',
          700: '#0f172a',
          800: '#0b1120',
          900: '#050816'
        },
        aurora: {
          400: '#22d3ee',
          500: '#14b8a6',
          600: '#0f766e'
        },
        sun: {
          400: '#fbbf24',
          500: '#f59e0b'
        }
      },
      boxShadow: {
        glow: '0 0 0 1px rgba(34,211,238,0.15), 0 24px 80px rgba(15,23,42,0.35)'
      },
      backgroundImage: {
        'mesh': 'radial-gradient(circle at top left, rgba(34,211,238,0.18), transparent 35%), radial-gradient(circle at top right, rgba(245,158,11,0.16), transparent 25%), linear-gradient(180deg, rgba(2,6,23,1), rgba(15,23,42,1))'
      }
    }
  },
  plugins: []
};
