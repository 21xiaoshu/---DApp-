pragma solidity ^0.4.25;

contract EthVoting {

    //附议人信息
    struct Voter {
        uint voteTimeStamp; //投票时的区块时间
        bool initialized;   //判断是否投过票的标志
    }

    //提案内容
    struct Proposal {
        string pName;        //提案标题
		string pCtx;         //提案内容
		address chairperson; //提案主持人
        uint voteCount;      //附议人数
        bool initialized;    //判断提案是否存在的标志
        uint limitTime;      //附议限制时间
		mapping(address => Voter) voters; //附议列表
    }

    //所有提案列表
    mapping(uint => Proposal) public proposals;
	
	//附议事件
	event VoteEvt(string indexed eventType, address _voter, uint timestamp);
	
	//提案事件
	event ProposeEvt(string indexed eventType, uint _proposalId, uint _limitTime);
	
	//创建新提案
	function createProposal(string _pName, string _pCtx, uint _limitTime) public returns (uint){
	  //新提案
	  Proposal memory proposal = Proposal({
                pName: _pName,
				pCtx: _pCtx,
				chairperson: msg.sender,
				initialized: true,
				limitTime: _limitTime,
                voteCount: 0 });
      
      //以区块时间作为ID	  
      uint pId = block.timestamp; 
      proposals[pId] = proposal;
      emit ProposeEvt("propose", pId, _limitTime);
      
      return pId;
	}
	
	//进行附议
	function doVoting(uint pId) public {
	  //提案是否存在
	  if (proposals[pId].initialized == false)
	    revert("proposal not exist");
	  
	  uint currentTime = block.timestamp;
	  
	  //是否已超过提案时限
	  if (proposals[pId].limitTime < currentTime)
	    revert("exceed voting time");
	  
	  //是否已经投过票
	  if (proposals[pId].voters[msg.sender].initialized == true)
	   revert("already vote");
	  
	  //新投票信息
	  Voter memory voter = Voter({
	     voteTimeStamp: block.timestamp,
	     initialized: true
	  });
    
	  //记录投票信息
	  proposals[pId].voters[msg.sender] = voter;
	  proposals[pId].voteCount+=1;
	  
	  emit VoteEvt("vote", msg.sender, block.timestamp);
	}	
	
	//查询是否附议
	function queryVoting(uint pId, address voterAddr) public view returns (uint){
	  //提案是否存在
	  if (proposals[pId].initialized == false)
	    revert("proposal not exist");
	  
	  //返回投票时间
	  return proposals[pId].voters[voterAddr].voteTimeStamp;
	}	
	
	//获取区块链时间
    function getBlockTime() public view returns (uint t) { 
     t = block.timestamp;
    }

    //查询提案标题
    function getProposalName(uint pId) public view returns (string s) { 
     s = proposals[pId].pName;
    } 	
	
	//查询提案内容
    function getProposalCtx(uint pId) public view returns (string s) { 
     s = proposals[pId].pCtx;
    }
	
	//查询提案内容
    function getProposalVCnt(uint pId) public view returns (uint v) { 
     v = proposals[pId].voteCount;
    }
	
	//查询提案期限
    function getProposalLimit(uint pId) public view returns (uint t) { 
     t = proposals[pId].limitTime;
    }
}