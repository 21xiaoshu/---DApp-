import { ref, watch } from 'vue'

const PREFIX = 'dapp_vue_contract_'

export function usePersistedAddr(routeKey) {
  const key = PREFIX + routeKey
  const address = ref(typeof localStorage !== 'undefined' ? localStorage.getItem(key) || '' : '')

  watch(address, (v) => {
    if (typeof localStorage === 'undefined') return
    const t = (v || '').trim()
    if (t) localStorage.setItem(key, t)
    else localStorage.removeItem(key)
  })

  return address
}
