pragma solidity ^0.4.24;

contract SongshanICOContract {

    string public constant name = "Songshan Token";	
	string public constant symbol = "STC";
    uint8 public totalSupply = 5; //代币总量
    
	event Transfer(address indexed _from, address indexed _to, uint _value);
    event Approval(address indexed _owner, address indexed _spender, uint _value);
	 
	event DoICO(address buyer, uint256 ethCoin, uint8 totalSupply);
	 
    //合约创建者的地址
    address public owner;
 
    //存储代币余额
    mapping(address => uint8) balances;
    
    //授权表
    mapping(address => mapping (address => uint256)) allowed;
 
    //修饰符指示只有合约创建者才可调用的函数
    modifier onlyOwner() {
      if (msg.sender != owner) {
        revert();
      }
      _;
    }
 
    //构造函数
    constructor() public{
     owner = msg.sender;	 
    }
				
	//购买ICO币
    function () public payable {
	
	emit DoICO(msg.sender, msg.value, totalSupply);
	
	  //条件1. 是否还有可以交易的代币
	  //条件2. 购买金额是否为1个以太币（ETH）
	  //条件3. 是否未曾购买
	  if (totalSupply > 0 &&
	      1000000000000000000 == msg.value &&
	        
		  balances[msg.sender] == 0) {
	   
		  //总量减1
		  totalSupply -= 1;
		  
		  //记录买一个代币
		  balances[msg.sender] = 1;	       		
	   } else {
	     //不符合任一条件
	     revert();
       }
    }
    
 
    //指定账户的代币余额
    function balanceOf(address _owner) public view returns (uint256 balance) {
        return balances[_owner];
    }
 
    //代币转账到指定的转入账户
    function transfer(address _to, uint8 _amount) public returns (bool success) {
        if (balances[msg.sender] >= _amount 
            && _amount > 0
            && balances[_to] + _amount > balances[_to]) {
            balances[msg.sender] -= _amount;
            balances[_to] += _amount;
            emit Transfer(msg.sender, _to, _amount);
            return true;
        } else {
            return false;
        }
    }
 
    //指定代币转账的转出与转入账户
    function transferFrom(
        address _from,
        address _to,
        uint8 _amount
    ) public returns (bool success) {
        if (balances[_from] >= _amount
            && allowed[_from][msg.sender] >= _amount
            && _amount > 0
            && balances[_to] + _amount > balances[_to]) {
            balances[_from] -= _amount;
            allowed[_from][msg.sender] -= _amount;
            balances[_to] += _amount;
            emit Transfer(_from, _to, _amount);
            return true;
        } else {
            return false;
        }
    }
 
    //从指定转出账户转账代币数量的授权
    function approve(address _spender, uint8 _amount) public returns (bool success) {
        allowed[msg.sender][_spender] = _amount;
        emit Approval(msg.sender, _spender, _amount);
        return true;
    }
    
	//查询授权额度
    function allowance(address _owner, address _spender) public view returns (uint256 remaining) {
        return allowed[_owner][_spender];
    }
	
	//查询智能合约的以太币余额 
	function contractETH() public view returns (uint256 bnumber) {
      return address(this).balance;
    }
	
	function icoEnding() public onlyOwner {
      owner.transfer(address(this).balance);
    }
}