import { Contract, isAddress } from 'ethers'

export function assertAddress(addr) {
  const a = (addr || '').trim()
  if (!a || !isAddress(a)) throw new Error('请输入有效的合约地址（0x…42 字符）')
  return a
}

export function makeContract(addr, abi, runner) {
  return new Contract(assertAddress(addr), abi, runner)
}
