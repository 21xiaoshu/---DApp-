import { ref } from 'vue'
import { BrowserProvider } from 'ethers'

const account = ref('')

export function useWeb3() {
  async function ensureEthereum() {
    if (typeof window === 'undefined' || !window.ethereum) {
      throw new Error('未检测到 MetaMask（或兼容的 EIP-1193 钱包）')
    }
    return window.ethereum
  }

  async function getProvider() {
    const eth = await ensureEthereum()
    return new BrowserProvider(eth)
  }

  async function connect() {
    const provider = await getProvider()
    await provider.send('eth_requestAccounts', [])
    const signer = await provider.getSigner()
    account.value = await signer.getAddress()
    return { provider, signer }
  }

  async function getSigner() {
    const provider = await getProvider()
    if (!account.value) {
      await provider.send('eth_requestAccounts', [])
    }
    const signer = await provider.getSigner()
    account.value = await signer.getAddress()
    return signer
  }

  /** 只读调用可用（未连接时也可） */
  async function readRunner() {
    try {
      return await getSigner()
    } catch {
      return await getProvider()
    }
  }

  return { account, connect, getProvider, getSigner, readRunner }
}
