<script setup>
import { ref } from 'vue'
import { Interface } from 'ethers'
import abi from '@/abis/EthVoting.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('EthVoting')
const { getSigner, readRunner } = useWeb3()
const pName = ref('提案标题')
const pCtx = ref('提案内容')
const limitTs = ref(String(Math.floor(Date.now() / 1000) + 3600))
const pId = ref('')
const voterQ = ref('')
const out = ref('')
const err = ref('')

async function propose() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.createProposal(pName.value, pCtx.value, BigInt(limitTs.value || '0'))
    const rec = await tx.wait()
    const iface = new Interface(abi)
    const target = addr.value.trim().toLowerCase()
    for (const log of rec.logs) {
      if (String(log.address).toLowerCase() !== target) continue
      try {
        const parsed = iface.parseLog(log)
        if (parsed?.name === 'ProposeEvt') {
          const idArg = parsed.args._proposalId ?? parsed.args[1]
          if (idArg != null) pId.value = String(idArg)
        }
      } catch {
        /* 非本合约事件 */
      }
    }
    out.value = '提案已创建，pId: ' + (pId.value || '(请查看交易日志)')
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function vote() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.doVoting(BigInt(pId.value || '0'))
    await tx.wait()
    out.value = '投票已确认'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function load() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const id = BigInt(pId.value || '0')
    const [name, ctx, cnt, lim, blk, qv] = await Promise.all([
      c.getProposalName(id),
      c.getProposalCtx(id),
      c.getProposalVCnt(id),
      c.getProposalLimit(id),
      c.getBlockTime(),
      voterQ.value.trim()
        ? c.queryVoting(id, voterQ.value.trim())
        : Promise.resolve(null)
    ])
    out.value = JSON.stringify(
      {
        getProposalName: name,
        getProposalCtx: ctx,
        voteCount: String(cnt),
        limitTime: String(lim),
        blockTime: String(blk),
        queryVoting: qv != null ? String(qv) : undefined
      },
      null,
      2
    )
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">
      <code>createProposal</code> 的 <code>_limitTime</code> 为<strong>绝对 Unix 时间戳</strong>（秒），须大于当前区块时间。
    </p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>标题</label>
      <input v-model="pName" type="text" />
      <label>内容</label>
      <input v-model="pCtx" type="text" />
    </div>
    <div class="row">
      <label>截止时间戳（秒）</label>
      <input v-model="limitTs" type="text" style="min-width: 260px" />
    </div>
    <button type="button" @click="propose">createProposal</button>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>提案 pId</label>
      <input v-model="pId" type="text" placeholder="uint256" />
      <button type="button" class="secondary" @click="vote">doVoting</button>
      <button type="button" class="secondary" @click="load">查询提案 / 链上时间</button>
    </div>
    <div class="row">
      <label>queryVoting 地址</label>
      <input v-model="voterQ" type="text" placeholder="可选" />
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
