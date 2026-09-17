import {defineConfig} from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
	plugins: [
		react(),
	],
	base: './',
	resolve: {
		tsconfigPaths: true,
	},
	server: {
		port: 3000,
		proxy: {
			'/api': {
				target: 'http://localhost:8080',
				changeOrigin: true,
				secure: false,        // Set to true if using valid SSL/HTTPS
				ws: false,            // Enable if you use WebSockets
				// rewrite: (path) => path.replace(/^\/api/, ''), // Strips '/api' from request
			},
		},
	},
	build: {
		rolldownOptions: {
			output: {
				codeSplitting: {
					groups: [
						{ name: 'react', test: /node_modules\/(react|react-dom|react-router)/ },
						{ name: 'chakra', test: /node_modules\/(@chakra-ui|@emotion|next-themes|framer-motion)/ },
						{ name: 'state', test: /node_modules\/(mobx|mobx-react-lite)/ },
						{ name: 'icons', test: /node_modules\/(react-icons|lucide|morphicons)/ },
						{ name: 'vendor', test: /node_modules/ },
					],
				},
			},
		}
	},
})
