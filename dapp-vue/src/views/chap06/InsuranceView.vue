<script setup>
import { ref } from 'vue'
import abi from '@/abis/InsuranceContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('Insurance')
const { getSigner, readRunner } = useWeb3()
const hospital = ref('')
const patientAddr = ref('')
const pname = ref('张三')
const paddr = ref('台北市')
const symptom = ref('咳嗽')
const cause = ref('感冒')
const day = ref('3')
const money = ref('5000')
const recordId = ref('1')
const out = ref('')
const err = ref('')

async function setH() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setHospital(hospital.value.trim())
    await tx.wait()
    out.value = 'setHospital OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function getH() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = 'hospital = ' + (await c.getHospital())
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function insPatient() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.insPatient(patientAddr.value.trim(), pname.value, paddr.value)
    await tx.wait()
    out.value = 'insPatient OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function insRecord() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.insRecord(
      patientAddr.value.trim(),
      symptom.value,
      cause.value,
      BigInt(day.value || '0'),
      BigInt(money.value || '0')
    )
    await tx.wait()
    out.value = 'insRecord OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function queryRec() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const pa = patientAddr.value.trim()
    const rid = BigInt(recordId.value || '0')
    const [sym, d, m] = await Promise.all([
      c.queryRecordCause(pa, rid),
      c.queryRecordDays(pa, rid),
      c.queryRecordMoney(pa, rid)
    ])
    out.value = JSON.stringify(
      { queryRecordCause_symptom: sym, days: d.toString(), money: m.toString() },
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
    <p class="hint">保险公司部署并 <code>setHospital</code>；医院 <code>insPatient</code> / <code>insRecord</code>。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>医院地址</label>
      <input v-model="hospital" type="text" placeholder="0x…" />
      <button type="button" @click="setH">setHospital（保险公司）</button>
      <button type="button" class="secondary" @click="getH">getHospital</button>
    </div>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>病人地址</label>
      <input v-model="patientAddr" type="text" placeholder="0x…" />
      <label>姓名</label>
      <input v-model="pname" type="text" />
      <label>住址</label>
      <input v-model="paddr" type="text" />
      <button type="button" class="secondary" @click="insPatient">insPatient（医院）</button>
    </div>
    <div class="row">
      <label>症状</label>
      <input v-model="symptom" type="text" />
      <label>病因</label>
      <input v-model="cause" type="text" />
      <label>天数</label>
      <input v-model="day" type="text" />
      <label>费用</label>
      <input v-model="money" type="text" />
      <button type="button" class="secondary" @click="insRecord">insRecord（医院）</button>
    </div>
    <div class="row">
      <label>recordId</label>
      <input v-model="recordId" type="text" />
      <button type="button" class="secondary" @click="queryRec">queryRecord*（医院/保险）</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
