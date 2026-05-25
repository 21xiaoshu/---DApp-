pragma solidity ^0.4.25;

contract NewsContract {
    
 //新闻主持人
 address public host;
 
 //记录一则新闻
 struct News {
  string newsCxt;
  uint accumulate;
  bool exist;
 }
    
 //存储所有新闻
 mapping(uint => News) public newsData;
    
 //总新闻数
 uint public newsCnt;
 
 //得到最多奖励的新闻之键（Key）
 uint public maxRewardNews;
    
 //添加新闻事件
 event AddNewsEvt(string indexed eventType, uint newsKey);
 
 //奖励新闻事件
 event RewardEvt(string indexed eventType, address sender, uint value);
 
 //记录受益人
 constructor () public {
   host = msg.sender;
 }
 
 //只有主持人可执行 
 modifier onlyHost() {
   require(msg.sender == host,
   "only host can do this");
    _;
 }
    
 //添加一则新闻
 function addNews(string newsCxt) public onlyHost returns(uint) {
   //发布总量加1
   newsCnt++;
         
   newsData[newsCnt].newsCxt = newsCxt;
   newsData[newsCnt].accumulate = 0;
   newsData[newsCnt].exist = true;
 
   //触发添加新闻事件
   emit AddNewsEvt("NewsAdd", newsCnt);
      
   return newsCnt;
 }
 
 //奖励一则新闻
 function rewardNews(uint newsKey) public payable {
   //主持人不可以奖励自己
   require(msg.sender != host, "host can not reward himself");
 
   //奖励金需大于0
   require(msg.value > 0, "reward value need grater than 0");
 	
   //新闻必须存在  
   require(newsData[newsKey].exist, "news not exist");
 	  
   //累加奖励  
   newsData[newsKey].accumulate += msg.value;
     
   //判断是否置换最高奖励的新闻
   if (newsData[newsKey].accumulate > newsData[maxRewardNews].accumulate)
    maxRewardNews = newsKey;
 
   //触发奖励事件
   emit RewardEvt("Reward", msg.sender, msg.value);
 }
 
 //查询新闻是否存在
 function isNewsExist(uint newsKey) public view returns(bool) {
   return newsData[newsKey].exist;
 }
    
 //阅读新闻内容
 function queryCtx(uint newsKey) public view returns(string) {
   //新闻必须存在  
   require(newsData[newsKey].exist,
 	  "news not exist");
 	  
   return newsData[newsKey].newsCxt;
 }
    
 //查询新闻累积奖励
 function queryReward(uint newsKey) public view returns(uint) {
  //新闻必须存在  
  require(newsData[newsKey].exist,
 	  "news not exist");
 	  
  return newsData[newsKey].accumulate;
 }

 //接收奖励
 function getReward() public onlyHost{
  host.transfer(address(this).balance);
 }
}