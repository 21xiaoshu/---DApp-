package chap06.sec01;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.web3j.crypto.Credentials;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import chap06.com.alc.TimeContract;

public class TimeChecker {
	public static void main(String[] args) {
		try {
			// 连接区块链节点
			String blockchainNode = "http://127.0.0.1:8080/";
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 设置合约地址
			String contractAddr = "0x5c4eb42dcce95f883155b0edca702c9ceb7563e0";

			// 获取合约封装对象
			TimeContract contract = TimeContract.load(contractAddr, web3, credentials, TimeContract.GAS_PRICE,
					TimeContract.GAS_LIMIT);

			//调用智能合约的函数
			BigInteger time = contract.getBlockTime().send();
			
			//将获取的区块时间转换成易读的时间格式
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			
			//将以秒为单位的结果乘上1000，转变成百万分之一秒
			cal.setTimeInMillis(time.longValueExact() * 1000);
			
			//显示执行结果
			System.out.println("seconds since the epoch:" + time.longValueExact());
			System.out.println("after format:" + dateFormat.format(cal.getTime()));
			
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}