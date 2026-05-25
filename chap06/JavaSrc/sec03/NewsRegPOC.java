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

import chap06.com.alc.RegisterContract;

public class NewsRegPOC {

	public static void main(String[] args) {
		new NewsRegPOC();
	}

	// 区块链节点地址
	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 智能合约地址
	private static String contractAddr = "0x7d9a6b46ea40683393ffa40327f5fbd5ceeaab3f";

	// 挖矿账户的密钥文件
	private String keyFilbase = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";

	long startTime = 0;
	long endTime = 0;

	public NewsRegPOC() {
		//注册一个新闻频道
		//regNews(keyFilbase, "16888", "0x298a71b8d049ccf6ee8cb6c9d5c31136e47f9e96", "真相新闻网");
		
		// 查询指定的新闻频道
		queryContract(keyFilbase, "16888", "0x9a8512326b0c74ec0fd066e17eb34877d361f790"); 
	}

	// 添加一则新闻
	private void regNews(String keyFile, String myPWD, String newsContractAddr, String newsContractName) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);

			int attemptsPerTxHash = 30;
			long frequency = 1000;

			// 记录交易开始时间
			startTime = System.currentTimeMillis();

			// 创建事务处理程序
			TransactionReceiptProcessor myProcessor = new QueuingTransactionReceiptProcessor(web3,
					new NewsRegCallBack(), attemptsPerTxHash, frequency);

			// 创建交易管理器
			TransactionManager transactionManager = new RawTransactionManager(web3, credentials, ChainId.NONE,
					myProcessor);

			// 获取合约封装对象
			RegisterContract contract = RegisterContract.load(contractAddr, web3, transactionManager,
					RegisterContract.GAS_PRICE, RegisterContract.GAS_LIMIT);

			// 添加一则新的新闻
			contract.regContract(newsContractAddr, newsContractName).sendAsync();
			
		} catch (Exception e) {
			System.out.println("添加新闻错误，错误：" + e);
		}
	}

	// 查询新闻频道
	private void queryContract(String keyFile, String myPWD, String newsContractAddr) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);

			// 获取合约封装对象
			RegisterContract contract = RegisterContract.load(contractAddr, web3, credentials,
					RegisterContract.GAS_PRICE, RegisterContract.GAS_LIMIT);

			// 查询新闻频道是否存在
			Boolean isExist = contract.isContractExist(newsContractAddr).send();
			System.out.println("新闻频道是否存在：" + isExist.booleanValue());

			// 查询新闻数量
			BigInteger newsCnt = contract.contractCnt().send();
			System.out.println("添加新闻数量：" + newsCnt);

			// 查询新闻频道
			String newsName = contract.addrToNameMapping(newsContractAddr).send();
			System.out.println("新闻频道名称：" + newsName);

		} catch (Exception e) {
			System.out.println("查询新闻频道错误，错误：" + e);
		}
	}
}

// 获取交易执行结果
class NewsRegCallBack implements Callback {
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
		System.out.println("news reg ID:" + nonIndexedValues.get(0).getValue());
	}

	public void exception(Exception exception) {
		System.out.println("交易失败，err：" + exception);
	}
}