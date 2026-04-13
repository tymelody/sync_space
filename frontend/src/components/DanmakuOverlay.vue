<template>
  <div class="danmaku-overlay" ref="overlayRef">
    <div v-for="(item, i) in activeDanmakus" :key="item._id"
         class="danmaku-item" :style="item.style">
      {{ item.content }}
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onUnmounted } from 'vue'

const props = defineProps({
  danmakus: { type: Array, default: () => [] }
})

const overlayRef = ref(null)
const activeDanmakus = ref([])
let idCounter = 0

const colors = ['#fff', '#ff6b6b', '#ffd93d', '#6bcb77', '#4d96ff', '#ff78ae', '#a0e4cb']

watch(() => props.danmakus.length, () => {
  const latest = props.danmakus[props.danmakus.length - 1]
  if (!latest) return

  const track = Math.floor(Math.random() * 8)
  const color = colors[Math.floor(Math.random() * colors.length)]
  const duration = 8 + Math.random() * 4

  const item = {
    _id: ++idCounter,
    content: latest.content,
    style: {
      top: `${track * 36 + 10}px`,
      color: color,
      animationDuration: `${duration}s`,
      textShadow: '1px 1px 2px rgba(0,0,0,0.5)'
    }
  }

  activeDanmakus.value.push(item)

  setTimeout(() => {
    activeDanmakus.value = activeDanmakus.value.filter(d => d._id !== item._id)
  }, duration * 1000)
})

onUnmounted(() => {
  activeDanmakus.value = []
})
</script>

<style scoped>
.danmaku-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.danmaku-item {
  position: absolute;
  white-space: nowrap;
  font-size: 16px;
  font-weight: 500;
  animation: danmaku-scroll linear forwards;
  right: -300px;
}

@keyframes danmaku-scroll {
  from {
    transform: translateX(0);
  }
  to {
    transform: translateX(calc(-100vw - 300px));
  }
}
</style>
