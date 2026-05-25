pragma solidity ^0.4.25;

contract RegisterContract {
    
 //注册合约主持人
 address public host;
 
 //总新闻合约数
 uint public contractCnt;
 
 //新闻合约ID与地址的映射
 mapping(uint => address) public idToAddrMapping;
    
 //新闻合约地址与昵称的映射
 mapping(address => string) public addrToNameMapping;
     
 //注册新闻合约事件
 event RegEvt(string indexed eventType, address contractAddr, string contractName);
 
 //记录主持人
 constructor () public {
   host = msg.sender;
   contractCnt = 0;
 }
    
 //注册新闻合约
 function regContract(address contractAddr, string contractName) public returns(uint){ 
   //合约昵称不可空白
   require(bytes(contractName).length != 0, "contract name can not empty");
   
   //合约地址不可重复
   require(bytes(addrToNameMapping[contractAddr]).length == 0, "contract address alredy registry");
	
	//合约总量加1
   contractCnt++;
         
   //记录合约ID与地址的映射   
   idToAddrMapping[contractCnt] = contractAddr;

   //记录合约地址与昵称的映射		 
   addrToNameMapping[contractAddr] = contractName;
 
   //触发添加新闻合约事件
   emit RegEvt("RegEvn", contractAddr, contractName);
   
   //返回注册后的键
   return contractCnt;
 }
 
 //查询合约地址是否已注册
 function isContractExist(address contractAddr) public view returns(bool) {
   if (bytes(addrToNameMapping[contractAddr]).length == 0)
     return false; //未注册
   else
     return true; //已注册
 }
}