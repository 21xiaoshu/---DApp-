pragma solidity ^0.4.25;

contract DigitalAssetContract {

	//购买事件	 
	event BuyEvent(string indexed eventType, address buyer, uint256 money);
	
	//错误事件	 
	event ErrEvent(string indexed eventType, address buyer, uint256 money);
	
	//设置事件	 
	event SetEvent(string indexed eventType, address buyer, string license);
	
    //记录数字资产
    mapping(address => string) assetDatas;
    			
	//购买数字资产
    function () public payable {
	  //以1个以太币购买
	  if (1000000000000000000 == msg.value) {
	     //触发购买事件
	    emit BuyEvent("buy", msg.sender, msg.value);
	  } else {
	    emit ErrEvent("err", msg.sender, msg.value);
	  }
    }
    
	//设置持有人的数字证书
    function setOwner(address owner, string license) public {
      assetDatas[owner] = license;
	  
	  emit SetEvent("set", owner, license);
    }
	
    //查询持有人的数字证书
    function queryByOwner(address owner) public view returns (string license) {
        return assetDatas[owner];
    }
}