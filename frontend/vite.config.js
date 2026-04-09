import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'path'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: false
    }),
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false
    })
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  define: {
    global: 'globalThis'
  },
  optimizeDeps: {
    exclude: ['stompjs']
  },
  build: {
    chunkSizeWarningLimit: 750,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return

          if (id.includes('@floating-ui')) {
            return 'ui-floating'
          }
          if (id.includes('element-plus/es/components')) {
            return 'ui-element-components'
          }
          if (id.includes('element-plus')) {
            return 'ui-element-core'
          }
          if (id.includes('vue') || id.includes('pinia') || id.includes('vue-router')) {
            return 'framework'
          }
          if (id.includes('axios')) {
            return 'http'
          }
          if (id.includes('sockjs-client') || id.includes('stompjs')) {
            return 'realtime'
          }
          if (id.includes('marked')) {
            return 'markdown'
          }
          return 'vendor'
        }
      }
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/ws': {
        target: 'http://localhost:8081',
        ws: true
      }
    }
  }
})
