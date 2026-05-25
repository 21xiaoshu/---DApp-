package chap06.sec02;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.Transfer;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

import chap06.com.alc.PayContract;

public class TransDApp {

	public static void main(String[] args) {
		new TransDApp();
	}

	//区块链节点URL
	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 智能合约地址
	private static String contractAddr = "0x36154dc6ad23eea0436aa9e09a0bdd50b2a15cac";

	//三个EOA的密钥文件
	private String keyFile01 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-25T03-41-09.743521200Z--576b11fb5d5c380fcf973b62c3ab59f19f9300fe";
	private String keyFile02 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-14T13-37-02.324633700Z--da85610910365341d3372fa350f865ce50224a91";
	private String keyFile03 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-14T13-38-25.785341700Z--acf34ee2ea0eeaca037b8fb9b64d5361f053da9a";

	//挖矿账户的密钥文件
	private String keyFilbase = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
	
	//三个EOA的区块链地址
	String user1 = "0x576B11Fb5D5C380fCF973b62C3aB59f19f9300fE";
	String user2 = "0xDa85610910365341D3372fa350F865Ce50224a91";
	String user3 = "0xacf34EE2EA0EeaCa037b8fB9B64D5361f053DA9a";

	public TransDApp() {	
		//User 2 传送数字加密货币智能合约
		transferETH(user2, contractAddr, keyFile02, "16888", "20.0");
		queryBalance();
		System.out.println("User2 to contract done");
		
		//User 3 传送数字加密货币智能合约
		transferETH(user3, contractAddr, keyFile03, "16888", "10.0");
		queryBalance();
		System.out.println("User3 to contract done");
		
		//智能合约将余额传送给User1
		contractToEOA(user1);
		queryBalance();		
	}

	// 转账以太币
	private void transferETH(String fromEOA, String toEOA, String keyFile, String pwd, String eth) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 验证签名对象
			Credentials credentials = WalletUtils.loadCredentials(pwd, keyFile);

			// 设置以太币数量
			BigInteger ethValue = Convert.toWei(eth, Convert.Unit.ETHER).toBigInteger();

			// 设置nonce随机数
			EthGetTransactionCount ethGetTransactionCount = web3
					.ethGetTransactionCount(fromEOA, DefaultBlockParameterName.LATEST).sendAsync().get();
			BigInteger nonce = ethGetTransactionCount.getTransactionCount();

			// 设置燃料Gas
			BigInteger gasPrice = new BigInteger("" + 1);
			BigInteger gasLimit = new BigInteger("" + 30000);

			// 创建RawTransaction对象
			RawTransaction rawTransaction = RawTransaction.createEtherTransaction(nonce, gasPrice, gasLimit, toEOA,
					ethValue);

			// 对交易进行签名与加密
			byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
			String hexValue = Numeric.toHexString(signedMessage);

			// 传送交易
			EthSendTransaction ethSendTransaction = web3.ethSendRawTransaction(hexValue).sendAsync().get();

			String txnHash = ethSendTransaction.getTransactionHash();
			System.out.println("传送以太币交易序号：" + txnHash);

		} catch (Exception e) {
			System.out.println("transferETH，错误：" + e);
		}
	}

	// 查询合约的余额
	private void queryBalance() {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定由挖矿账户执行合约函数
			String coinBaseFile = keyFilbase;
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 获取合约封装对象
			PayContract contract = PayContract.load(contractAddr, web3, credentials, PayContract.GAS_PRICE,
					PayContract.GAS_LIMIT);

			// 查询合约余额
			BigInteger balance = contract.queryBalance().send();
			System.out.println("合约以太币余额：" + balance.doubleValue());

		} catch (Exception e) {
			System.out.println("合约以太币余额，错误：" + e);
		}
	}

	// 合约把以太币转账给指定的EOA账户
	private void contractToEOA(String toEOA) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = keyFilbase;
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 获取合约封装对象
			PayContract contract = PayContract.load(contractAddr, web3, credentials, PayContract.GAS_PRICE,
					PayContract.GAS_LIMIT);

			// 合约把以太币转账给指定的EOA账户
			contract.transEth(toEOA).send();
			System.out.println("合约转账以太币");

		} catch (Exception e) {
			System.out.println("合约转账以太币，错误：" + e);
		}
	}

}