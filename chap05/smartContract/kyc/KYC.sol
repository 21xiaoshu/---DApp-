pragma solidity 0.4.25;

contract KYC { 
 
 //自定义的结构类型
 struct customer {
  string name; //姓名
  uint8  age;  //年龄
 }
 
 //映射EOA与数据 
 mapping(uint => customer) private customers;
 
 //将信息记录在日志中  
 event InsertEvn(address indexed _from, uint id, string name);
 
 //添加客户
 function doInsert(uint id, string name, uint8 age) public {  
  customers[id].name = name;  
  customers[id].age = age;
  emit InsertEvn(msg.sender, id, name);
 }
 
 function queryName(uint id) public view returns (string) {
  return customers[id].name;
 }

 function queryAge(uint id) public view returns (uint8) {
  return customers[id].age;
 } 
}