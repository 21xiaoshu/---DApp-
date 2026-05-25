pragma solidity ^0.4.25;

contract InsuranceContract {
    
 //医院EOA
 address private hospital;
 
 //保险公司EOA
 address private insuranceCorp;
 
 //病历信息
 struct MedicalRecord {
  string symptom;	//症状
  string cause;		//病因
  uint day;		    //住院天数
  uint money;		//住院花费
  bool exist;
 }
 
 //病人信息
 struct Patient {
  string name;	    //姓名
  string addr;	    //家庭地址
  uint recordCnt;   //病历总量
  mapping(uint => MedicalRecord) records; //病历
  bool exist;
 }
 
 //存储所有病人基本信息
 mapping(address => Patient) private patientData;
 
 //记录合约主持人(保险公司)
 constructor () public {
   insuranceCorp = msg.sender;
 }
 	
 //只有保险公司才可执行 
 modifier onlyInsuranceCorp() {
   require(msg.sender == insuranceCorp,
   "only insuranceCorp can do this");
    _;
 }
 
 //只有医院才可执行 
 modifier onlyHospital() {
   require(msg.sender == hospital,
   "only hospital can do this");
    _;
 }
  
 //只有医院和保险公司才可执行 
 modifier onlyHospitalAndInsuranceCorp() {
   require(msg.sender == hospital || msg.sender == insuranceCorp,
   "only hospital and insuranceCorp can do this");
    _;
 }
  
 //设置医院EOA
 function setHospital(address _hospital) public onlyInsuranceCorp {
  hospital = _hospital;
 }
	
 //查询医院地址  
 function getHospital() public view returns(address) {
  return hospital;
 }
 
 //添加一笔病人信息
 function insPatient(address patientAddr, string name,string addr) public onlyHospital {
  require(!isPatientExist(patientAddr), "patient data already exist");
		 
   patientData[patientAddr].name = name; 
   patientData[patientAddr].addr = addr;
   patientData[patientAddr].recordCnt = 0;
   patientData[patientAddr].exist = true;
   
   emit InsPatientEvnt("insPatient", patientAddr);
 }
 
 //查询病人信息是否存在
 function isPatientExist(address patientAddr) public view returns(bool) {
   return patientData[patientAddr].exist;
 }
 
 //添加病人事件
 event InsPatientEvnt(string indexed eventType, address patientAddr);
 
 //添加一笔离院申请
 function insRecord(address patientAddr, string symptom, string cause, uint day, uint money) public onlyHospital returns(uint){
   require(isPatientExist(patientAddr), 
		 "patient data not exist");
   
   //病历序号加1   
   patientData[patientAddr].recordCnt+=1;
   uint inx = patientData[patientAddr].recordCnt;
   
   //新离院信息
   MedicalRecord memory record = MedicalRecord({
	 symptom: symptom,	//症状
	 cause: cause,		//病因
	 day: day,			//住院天数
	 money: money,		//住院花费	 
	 exist: true		//确认信息存在
   });
	
   //添加病历到病人记录中
   patientData[patientAddr].records[inx] = record;
	
   //触发离院事件
   emit InsRecordEvnt("insRecord", patientAddr, inx, day, money);
   
   //返回病历序号
   return inx; 
 }
 
 //离院申请事件
 event InsRecordEvnt(string indexed eventType, address patientAddr, uint recordID, uint day, uint money);
 
 //查询离院申请信息——病因
 function queryRecordCause(address patientAddr, uint recordID) public onlyHospitalAndInsuranceCorp view returns(string){
   require(isPatientExist(patientAddr), 
		 "patient data not exist");

   require(patientData[patientAddr].records[recordID].exist, 
		 "medical record not exist");
   	
   return patientData[patientAddr].records[recordID].symptom;
 }
 
 //查询离院申请信息——住院天数
 function queryRecordDays(address patientAddr, uint recordID) public onlyHospitalAndInsuranceCorp view returns(uint){
   require(isPatientExist(patientAddr), 
		 "patient data not exist");

   require(patientData[patientAddr].records[recordID].exist, 
		 "medical record not exist");
   	
   return patientData[patientAddr].records[recordID].day;
 }
 
 //查询离院申请信息——住院费用
 function queryRecordMoney(address patientAddr, uint recordID) public onlyHospitalAndInsuranceCorp view returns(uint){
   require(isPatientExist(patientAddr), 
		 "patient data not exist");

   require(patientData[patientAddr].records[recordID].exist, 
		 "medical record not exist");
   	
   return patientData[patientAddr].records[recordID].money;
 }
}