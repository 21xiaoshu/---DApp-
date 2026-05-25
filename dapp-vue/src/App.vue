<script setup>
import { computed } from 'vue'
import { useRoute, RouterLink, RouterView } from 'vue-router'

const route = useRoute()
const title = computed(() => route.meta.title || 'DApp')

const groups = [
  {
    name: '第3章',
    links: [
      { to: '/chap03/hello-world', label: 'HelloWorld' },
      { to: '/chap03/multiply', label: 'Multiply' }
    ]
  },
  {
    name: '第4章',
    links: [
      { to: '/chap04/store-my-state', label: 'StoreMyState' },
      { to: '/chap04/songshan-ico', label: 'SongshanICO' }
    ]
  },
  {
    name: '第5章',
    links: [
      { to: '/chap05/deploy-hello', label: 'DeployHelloWorld' },
      { to: '/chap05/adder', label: 'Adder (pure)' },
      { to: '/chap05/state-adder', label: 'stateAdder' },
      { to: '/chap05/state-adder2', label: 'stateAdder2' },
      { to: '/chap05/case2', label: 'case2Contr' },
      { to: '/chap05/fun2', label: 'fun2Contr' },
      { to: '/chap05/age', label: 'ageContr' },
      { to: '/chap05/oracle', label: 'MySimpleOracle' },
      { to: '/chap05/digital-asset', label: 'DigitalAsset' },
      { to: '/chap05/kyc', label: 'KYC' }
    ]
  },
  {
    name: '第6章',
    links: [
      { to: '/chap06/eth-voting', label: 'EthVoting' },
      { to: '/chap06/time', label: 'TimeContract' },
      { to: '/chap06/open-auction', label: 'OpenAuction' },
      { to: '/chap06/pay', label: 'PayContract' },
      { to: '/chap06/news', label: 'NewsContract' },
      { to: '/chap06/register', label: 'RegisterContract' },
      { to: '/chap06/supply-chain', label: 'SupplyChain' },
      { to: '/chap06/insurance', label: 'Insurance' },
      { to: '/chap06/eth-pump', label: 'EthPump' }
    ]
  }
]
</script>

<template>
  <div class="layout">
    <aside>
      <h1 style="font-size: 1.1rem; margin: 0 0 1rem">Vue + ethers.js</h1>
      <template v-for="g in groups" :key="g.name">
        <h2>{{ g.name }}</h2>
        <nav>
          <RouterLink v-for="l in g.links" :key="l.to" :to="l.to">{{ l.label }}</RouterLink>
        </nav>
      </template>
    </aside>
    <main>
      <h1 style="margin-top: 0; font-size: 1.25rem">{{ title }}</h1>
      <RouterView />
    </main>
  </div>
</template>
