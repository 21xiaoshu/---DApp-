package chap06.sec03;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Uint;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.ChainId;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.response.Callback;
import org.web3j.tx.response.QueuingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;
import org.web3j.utils.Convert;

import chap06.com.alc.NewsContract;

public class NewsPOC {

	public static void main(String[] args) {
		new NewsPOC();
	}

	// 区块链节点地址
	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 智能合约地址
	private static String contractAddr = "0x9a8512326b0c74ec0fd066e17eb34877d361f790";

	// 密钥文件的存储路径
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

	public NewsPOC() {
		// createNews(keyFilbase, "16888", "油价重挫与中美贸易战，营收持续衰退");

		// 多位读者或听众对新闻进行奖励
		// rewardNews(keyFile01, "16888", 5, 2);

		// 第二位读者或听众进行奖励
		// rewardNews(keyFile02, "16888", 5, 10);

		// 查询指定的新闻
		queryNews(keyFilbase, "16888", 5);
	}

	// 添加一则新闻
	private void createNews(String keyFile, String myPWD, String newCtx) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);
			System.out.println("身份验证");

			int attemptsPerTxHash = 30;
			long frequency = 1000;

			// 记录交易开始时间
			startTime = System.currentTimeMillis();

			// 创建事务处理程序
			TransactionReceiptProcessor myProcessor = new QueuingTransactionReceiptProcessor(web3,
					new NewsCreateCallBack(), attemptsPerTxHash, frequency);

			// 创建交易管理器
			TransactionManager transactionManager = new RawTransactionManager(web3, credentials, ChainId.NONE,
					myProcessor);
			System.out.println("创建交易管理器");

			// 获取合约封装对象
			NewsContract contract = NewsContract.load(contractAddr, web3, transactionManager, NewsContract.GAS_PRICE,
					NewsContract.GAS_LIMIT);
			System.out.println("获取合约");

			// 添加一则新的新闻
			contract.addNews(newCtx).sendAsync();
			System.out.println("添加新闻");
		} catch (Exception e) {
			System.out.println("添加新闻错误，错误：" + e);
		}
	}

	// 奖励一则新闻
	private void rewardNews(String keyFile, String myPWD, int newsKey, int eth) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);

			// 获取合约封装对象
			NewsContract contract = NewsContract.load(contractAddr, web3, credentials, NewsContract.GAS_PRICE,
					NewsContract.GAS_LIMIT);

			// 奖励一则新闻
			BigInteger weiValue = Convert.toWei("" + eth, Convert.Unit.ETHER).toBigInteger();
			contract.rewardNews(new BigInteger("" + newsKey), weiValue).send();

		} catch (Exception e) {
			System.out.println("奖励新闻错误，错误：" + e);
		}
	}

	// 查询一则新闻
	private void queryNews(String keyFile, String myPWD, int newsKey) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);
			System.out.println("身份验证");

			// 记录交易开始时间
			startTime = System.currentTimeMillis();

			// 获取合约封装对象
			NewsContract contract = NewsContract.load(contractAddr, web3, credentials, NewsContract.GAS_PRICE,
					NewsContract.GAS_LIMIT);
			System.out.println("获取合约");

			// 查询新闻是否存在
			Boolean isExist = contract.isNewsExist(new BigInteger("" + newsKey)).send();
			System.out.println("新闻是否存在：" + isExist.booleanValue());

			// 查询新闻内容
			String newsCxt = contract.queryCtx(new BigInteger("" + newsKey)).send();
			System.out.println("新闻内容：" + newsCxt);

			// 查询新闻累积奖励
			BigInteger reward = contract.queryReward(new BigInteger("" + newsKey)).send();
			System.out.println("新闻的累积奖励：" + reward);

		} catch (Exception e) {
			System.out.println("查询新闻错误，错误：" + e);
		}
	}
}

// 处理函数具有整数返回值
class NewsCreateCallBack implements Callback {
	// 交易被接受的回调函数
	public void accept(TransactionReceipt recp) {

		// 定义函数返回值
		Function function = new Function("", Collections.<Type>emptyList(), Arrays.asList(new TypeReference<Uint>() {
		}));

		// 获取返回值
		List<Log> list = recp.getLogs();
		List<Type> nonIndexedValues = FunctionReturnDecoder.decode(list.get(0).getData(),
				function.getOutputParameters());

		// 第一个返回值是uint
		BigInteger newsKey = (BigInteger) nonIndexedValues.get(0).getValue();
		System.out.println("news ID:" + newsKey.intValue());
	}

	public void exception(Exception exception) {
		System.out.println("交易失败，err：" + exception);
	}
}