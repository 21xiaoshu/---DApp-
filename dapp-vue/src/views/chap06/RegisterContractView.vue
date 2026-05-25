<script setup>
import { ref } from 'vue'
import abi from '@/abis/RegisterContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('RegisterContract')
const { getSigner, readRunner } = useWeb3()
const regAddr = ref('')
const regName = ref('我的新闻合约')
const qAddr = ref('')
const qId = ref('1')
const out = ref('')
const err = ref('')

async function refresh() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const [host, cnt] = await Promise.all([c.host(), c.contractCnt()])
    out.value = JSON.stringify({ host, contractCnt: String(cnt) }, null, 2)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function reg() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.regContract(regAddr.value.trim(), regName.value)
    const rec = await tx.wait()
    out.value = '注册成功 block ' + rec.blockNumber
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function query() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const id = BigInt(qId.value || '0')
    const a = await c.idToAddrMapping(id)
    const n = await c.addrToNameMapping(qAddr.value.trim())
    const ex = await c.isContractExist(qAddr.value.trim())
    out.value = JSON.stringify({ idToAddr: a, addrToName: n, isContractExist: ex }, null, 2)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">登记新闻合约地址与昵称。</p>
    <div class="row">
      <label>Register 合约</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="refresh">读取 host / 已注册数量</button>
    <div class="row">
      <label>被注册合约地址</label>
      <input v-model="regAddr" type="text" placeholder="NewsContract 地址" />
      <label>昵称</label>
      <input v-model="regName" type="text" />
      <button type="button" @click="reg">regContract</button>
    </div>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>id</label>
      <input v-model="qId" type="text" />
      <label>地址映射查询</label>
      <input v-model="qAddr" type="text" placeholder="0x…" />
      <button type="button" class="secondary" @click="query">查询映射</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
