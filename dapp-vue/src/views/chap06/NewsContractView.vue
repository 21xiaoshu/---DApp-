<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/NewsContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('NewsContract')
const { getSigner, readRunner } = useWeb3()
const ctx = ref('新闻内容')
const newsKey = ref('1')
const rewardEth = ref('0.001')
const out = ref('')
const err = ref('')

async function refresh() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const [host, cnt, maxR] = await Promise.all([c.host(), c.newsCnt(), c.maxRewardNews()])
    out.value = JSON.stringify(
      { host, newsCnt: String(cnt), maxRewardNews: String(maxR) },
      null,
      2
    )
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function addNews() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.addNews(ctx.value)
    const rec = await tx.wait()
    out.value = 'addNews 已确认 block ' + rec.blockNumber
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function readNews() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const k = BigInt(newsKey.value || '0')
    const ex = await c.isNewsExist(k)
    const body = ex ? await c.queryCtx(k) : ''
    const rw = ex ? (await c.queryReward(k)).toString() : ''
    out.value = JSON.stringify({ exist: ex, queryCtx: body, queryReward: rw }, null, 2)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function reward() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.rewardNews(BigInt(newsKey.value || '0'), { value: parseEther(rewardEth.value || '0') })
    await tx.wait()
    out.value = '打赏已确认'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function withdraw() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.getReward()
    await tx.wait()
    out.value = '主持人已提取合约余额'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>addNews</code> / <code>getReward</code> 仅 host；读者 <code>rewardNews</code> 需付 ETH。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="refresh">读取 host / 计数</button>
    <div class="row">
      <label>新闻正文</label>
      <input v-model="ctx" type="text" style="min-width: 280px" />
      <button type="button" @click="addNews">addNews（host）</button>
    </div>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>newsKey</label>
      <input v-model="newsKey" type="text" />
      <button type="button" class="secondary" @click="readNews">queryCtx / queryReward</button>
    </div>
    <div class="row">
      <label>打赏 ETH</label>
      <input v-model="rewardEth" type="text" />
      <button type="button" class="secondary" @click="reward">rewardNews</button>
      <button type="button" class="secondary" @click="withdraw">getReward（host）</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
