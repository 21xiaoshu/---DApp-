pragma solidity ^0.4.25;

contract OpenAuction {
    
    //version
    uint public ver=5;
    
	//拍卖开始时间
    uint public auctionStart;
	
	//拍卖期限
    uint public auctionLimit;
	
	//拍卖受益人
    address public beneficiary;

    //最高出价者
    address public highestBidder;

    //最高出价
    uint public highestBid;

	//拍卖开始标志
    bool public startFlg;
	
    //拍卖结束标志
    bool public endFlg;

    //更高出价事件
    event HighBidEvt(address bidder, uint amount);
	
	//拍卖开始事件
    event AuctionStartEvt(address starter);
	
    //拍卖结束事件
    event AuctionEndedEvt(address winner, uint amount);

	//出价事件
    event BidEvt(address bidder, uint amount);
	
    //进行出价
    function () public payable {
	    emit BidEvt(msg.sender, msg.value);
	
        //拍卖需已经开始
        require(startFlg, "auction not yet start");
		 
		//最高出价者不是当前出价竞标者（即已经是最高出价者没有再次出价太高自己的最高价格）
		require(highestBidder != msg.sender, "You are highest bidder");
		
        //区块时间需早于拍卖期限
        require(now <= auctionLimit, "auction ended");

        //出价需高于最高金额
        require(msg.value > highestBid, "less than highest bid");

		//拍卖开始时的最高出价金额为0
		//若不为0，代表已经有人出过价
		//应该将前一位出价者的拍卖金退还
        if (highestBid != 0) {
          highestBidder.transfer(highestBid);
        }
		
		//记录新的最高出价者与金额
        highestBidder = msg.sender; 
        highestBid = msg.value;
         
        //发送更高出价事件
        emit HighBidEvt(msg.sender, msg.value);
    }

	//启动拍卖活动
	function setAuctionStart(uint _timeLimit) public {
	   //前提是拍卖还没开始
       require(!startFlg, "auction already start");
		
	   beneficiary = msg.sender;
	   auctionStart = now;
		
	   //设置拍卖期限	
       auctionLimit = now + _timeLimit;
	   
	   //设置拍卖已开始
	   startFlg = true;
	   
	   //拍卖开始事件
	   emit AuctionStartEvt(msg.sender);
    }
	
    //结束拍卖
    function setAuctionEnd() public {
        //区块时间需大于拍卖期限
        require(now >= auctionLimit, "auction not yet ended");
        
        //拍卖需还没设置为已结束		
        require(!endFlg, "auction already ended");

        //设置拍卖结束
        endFlg = true;
        emit AuctionEndedEvt(highestBidder, highestBid);

        //将最高竞标金额，移交给给主持人
        beneficiary.transfer(highestBid);
    }
}