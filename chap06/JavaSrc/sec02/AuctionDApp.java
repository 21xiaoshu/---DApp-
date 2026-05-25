package chap06.sec02;

import java.math.BigInteger;
import java.util.List;

import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthGetTransactionReceipt;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.http.HttpService;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

import chap06.com.alc.OpenAuction;

public class AuctionDApp {

	public static void main(String[] args) {
		new AuctionDApp();
	}

	//区块链节点地址
	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 智能合约地址
	private static String contractAddr = "0xa95eaac45799954c6c362d733c53b1440a035519";

	// 密钥文件存储路径
	private String keyFile01 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-25T03-41-09.743521200Z--576b11fb5d5c380fcf973b62c3ab59f19f9300fe";
	private String keyFile02 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-14T13-37-02.324633700Z--da85610910365341d3372fa350f865ce50224a91";
	private String keyFile03 = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-14T13-38-25.785341700Z--acf34ee2ea0eeaca037b8fb9b64d5361f053da9a";

	// 挖矿账户的密钥文件
	private String keyFilbase = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";

	// 测试用EOA
	String user1 = "0x576B11Fb5D5C380fCF973b62C3aB59f19f9300fE";
	String user2 = "0xDa85610910365341D3372fa350F865Ce50224a91";
	String user3 = "0xacf34EE2EA0EeaCa037b8fB9B64D5361f053DA9a";

	long startTime = 0;
	long endTime = 0;

	public AuctionDApp() {
		// 启动拍卖
		openAuction(120);

		long startTime2 = 0;
		long endTime2 = 0;

		startTime2 = System.currentTimeMillis();

		// 等待到开始拍卖
		boolean isAuctionOpen = queryAuction();
		while (!isAuctionOpen) {
			isAuctionOpen = queryAuction();
		}

		// 第一位竞标者出价
		transferETH(user1, contractAddr, keyFile01, "16888", "10.0");

		endTime2 = System.currentTimeMillis();
		System.out.println("user 1 出价结束：" + (endTime2 - startTime2) + " ms");

		try {
			Thread.sleep(1000 * 20 * 1);
		} catch (Exception e) {
		}

		startTime2 = System.currentTimeMillis();

		// 第二位竞标者出价
		transferETH(user2, contractAddr, keyFile02, "16888", "20.0");

		endTime2 = System.currentTimeMillis();
		System.out.println("user 2出价结束：" + (endTime2 - startTime2) + " ms");

		try {
			Thread.sleep(1000 * 120 * 1);
		} catch (Exception e) {
		}

		// 结束拍卖活动
		endAuction();
		
		//查询拍卖结果
		queryAuction();
	}

	// 启动拍卖活动
	private void openAuction(int timeLimit) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = keyFile03;
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 获取合约封装对象
			OpenAuction contract = OpenAuction.load(contractAddr, web3, credentials, OpenAuction.GAS_PRICE,
					OpenAuction.GAS_LIMIT);

			// 设置拍卖期间为180秒
			BigInteger _timeLimit = new BigInteger("" + timeLimit);
			contract.setAuctionStart(_timeLimit).send();
			System.out.println("设置拍卖开始");

		} catch (Exception e) {
			System.out.println("设置拍卖开始，错误：" + e);
		}
	}

	// 结束拍卖
	private void endAuction() {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = keyFile03;
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			startTime = System.currentTimeMillis();

			// 获取合约封装对象
			OpenAuction contract = OpenAuction.load(contractAddr, web3, credentials, OpenAuction.GAS_PRICE,
					OpenAuction.GAS_LIMIT);

			// 结束拍卖
			contract.setAuctionEnd().sendAsync();
			System.out.println("设置拍卖结束");

		} catch (Exception e) {
			System.out.println("设置拍卖结束，错误：" + e);
		}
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
			BigInteger gasLimit = new BigInteger("" + 80000);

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

	// 查询拍卖情况
	public boolean queryAuction() {
		boolean isAuctionOpen = false;
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = keyFilbase;
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 获取合约封装对象
			OpenAuction contract = OpenAuction.load(contractAddr, web3, credentials, OpenAuction.GAS_PRICE,
					OpenAuction.GAS_LIMIT);

			System.out.println("拍卖开始时间：" + contract.auctionStart().send());
			isAuctionOpen = contract.startFlg().send();
			System.out.println("拍卖开始标志：" + isAuctionOpen);

			System.out.println("拍卖结束时间：" + contract.auctionLimit().send());
			System.out.println("拍卖结束标志：" + contract.endFlg().send());

			System.out.println("受益人：" + contract.highestBidder().send());
			System.out.println("最高竞标金额：" + contract.highestBid().send());

		} catch (Exception e) {
			System.out.println("queryAuction 错误：" + e);
		}
		return isAuctionOpen;
	}

}