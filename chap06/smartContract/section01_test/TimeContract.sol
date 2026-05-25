pragma solidity 0.4.25;

contract TimeContract { 
 
 //获取区块链时间
 function getBlockTime() public view returns (uint t) { 
   t = block.timestamp;
 } 
}
