import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/chap03/hello-world' },
  {
    path: '/chap03/hello-world',
    meta: { title: 'HelloWorld' },
    component: () => import('@/views/chap03/HelloWorldView.vue')
  },
  {
    path: '/chap03/multiply',
    meta: { title: 'Multiply' },
    component: () => import('@/views/chap03/MultiplyView.vue')
  },
  {
    path: '/chap04/store-my-state',
    meta: { title: 'StoreMyState' },
    component: () => import('@/views/chap04/StoreMyStateView.vue')
  },
  {
    path: '/chap04/songshan-ico',
    meta: { title: 'SongshanICOContract' },
    component: () => import('@/views/chap04/SongshanICOView.vue')
  },
  {
    path: '/chap05/deploy-hello',
    meta: { title: 'DeployHelloWorld' },
    component: () => import('@/views/chap05/DeployHelloWorldView.vue')
  },
  {
    path: '/chap05/adder',
    meta: { title: 'Adder' },
    component: () => import('@/views/chap05/AdderView.vue')
  },
  {
    path: '/chap05/state-adder',
    meta: { title: 'stateAdder' },
    component: () => import('@/views/chap05/StateAdderView.vue')
  },
  {
    path: '/chap05/state-adder2',
    meta: { title: 'stateAdder2' },
    component: () => import('@/views/chap05/StateAdder2View.vue')
  },
  {
    path: '/chap05/case2',
    meta: { title: 'case2Contr' },
    component: () => import('@/views/chap05/Case2View.vue')
  },
  {
    path: '/chap05/fun2',
    meta: { title: 'fun2Contr' },
    component: () => import('@/views/chap05/Fun2View.vue')
  },
  {
    path: '/chap05/age',
    meta: { title: 'ageContr' },
    component: () => import('@/views/chap05/AgeView.vue')
  },
  {
    path: '/chap05/oracle',
    meta: { title: 'MySimpleOracle' },
    component: () => import('@/views/chap05/OracleView.vue')
  },
  {
    path: '/chap05/digital-asset',
    meta: { title: 'DigitalAssetContract' },
    component: () => import('@/views/chap05/DigitalAssetView.vue')
  },
  {
    path: '/chap05/kyc',
    meta: { title: 'KYC' },
    component: () => import('@/views/chap05/KycView.vue')
  },
  {
    path: '/chap06/eth-voting',
    meta: { title: 'EthVoting' },
    component: () => import('@/views/chap06/EthVotingView.vue')
  },
  {
    path: '/chap06/time',
    meta: { title: 'TimeContract' },
    component: () => import('@/views/chap06/TimeContractView.vue')
  },
  {
    path: '/chap06/open-auction',
    meta: { title: 'OpenAuction' },
    component: () => import('@/views/chap06/OpenAuctionView.vue')
  },
  {
    path: '/chap06/pay',
    meta: { title: 'PayContract' },
    component: () => import('@/views/chap06/PayContractView.vue')
  },
  {
    path: '/chap06/news',
    meta: { title: 'NewsContract' },
    component: () => import('@/views/chap06/NewsContractView.vue')
  },
  {
    path: '/chap06/register',
    meta: { title: 'RegisterContract' },
    component: () => import('@/views/chap06/RegisterContractView.vue')
  },
  {
    path: '/chap06/supply-chain',
    meta: { title: 'SupplyChainContract' },
    component: () => import('@/views/chap06/SupplyChainView.vue')
  },
  {
    path: '/chap06/insurance',
    meta: { title: 'InsuranceContract' },
    component: () => import('@/views/chap06/InsuranceView.vue')
  },
  {
    path: '/chap06/eth-pump',
    meta: { title: 'EthPump' },
    component: () => import('@/views/chap06/EthPumpView.vue')
  }
]

export default createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})
