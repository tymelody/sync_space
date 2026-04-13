import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useRoomStore = defineStore('room', () => {
  const currentRoom = ref(null)
  const ws = ref(null)
  const members = ref([])
  const danmakus = ref([])
  const isConnected = ref(false)

  function setRoom(room) {
    currentRoom.value = room
  }

  function addDanmaku(danmaku) {
    danmakus.value.push(danmaku)
    if (danmakus.value.length > 200) {
      danmakus.value = danmakus.value.slice(-100)
    }
  }

  function clearRoom() {
    currentRoom.value = null
    members.value = []
    danmakus.value = []
    isConnected.value = false
    if (ws.value) {
      ws.value.close()
      ws.value = null
    }
  }

  return { currentRoom, ws, members, danmakus, isConnected, setRoom, addDanmaku, clearRoom }
})
