package chap06.sec05;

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
import org.web3j.crypto.Hash;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.http.HttpService;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

import chap06.com.alc.InsuranceContract;
import rx.Subscription;
import rx.functions.Action1;

public class InsuranceCorp {

	public static void main(String[] args) {
		new InsuranceCorp();
	}

	// 区块链节点地址
	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 智能合约地址
	private static String contractAddr = "0xc6a3fb214038e574fff84d358eb080d3200c5fe3";

	// 保险公司密钥文件
	private String insuranceCorpKey = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";

	// 保险公司EOA
	String insuranceCorp = "0x4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";

	// 医院密钥文件
	private String hospitalKey = "C:\\MyGeth\\node01\\keystore\\UTC--2018-11-25T03-41-09.743521200Z--576b11fb5d5c380fcf973b62c3ab59f19f9300fe";

	// 医院EOA
	String hospital = "0x576B11Fb5D5C380fCF973b62C3aB59f19f9300fE";

	// 保险客户EOA
	String patient = "0xDa85610910365341D3372fa350F865Ce50224a91";

	public InsuranceCorp() {
		// step1. 保险公司设置医院EOA
		initHospital(insuranceCorpKey, "16888", hospital);

		// step2. 监听离院申请事件
		startOracle(contractAddr);		
	}

	// 设置医院
	private void initHospital(String keyFile, String myPWD, String hospital) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账号和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);

			// 获取合约封装对象
			InsuranceContract contract = InsuranceContract.load(contractAddr, web3, credentials,
					InsuranceContract.GAS_PRICE, InsuranceContract.GAS_LIMIT);

			// 设置医院地址
			contract.setHospital(hospital).send();
			System.out.println("设置医院，完成");

		} catch (Exception e) {
			System.out.println("设置医院错误，错误：" + e);
		}
	}

	// 传送ETH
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

	// 启动Oracle服务
	public void startOracle(String contractAddr) {
		try {
			// 连接区块链节点

			Admin web3 = Admin.build(new HttpService(blockchainNode));

			// 设置过滤条件
			EthFilter filter = new EthFilter(DefaultBlockParameterName.LATEST, DefaultBlockParameterName.LATEST,
					contractAddr);

			// 获取事件topic的哈希编码
			String eventTopicHash = Hash.sha3String("insRecord");

			// 交易事件的日志（Log）
			Function transLog = new Function("", Collections.<Type>emptyList(),
					Arrays.asList(new TypeReference<Uint>() { },
					new TypeReference<Uint>() { }, 
					new TypeReference<Uint>() { },
					new TypeReference<Uint>() {	})
			);

			System.out.println("Oracle service start...");
			
			// 持续监听事件
			Subscription subscription = web3.ethLogObservable(filter).subscribe(new Action1<Log>() {
				public void call(Log log) {
					List<String> list = log.getTopics();
					// 遍历事件中的Topic
					for (String topic : list) {
						if (topic.equals(eventTopicHash)) {
							System.out.println("处理交易事件");
							handleTransEvent(log, transLog);
						}
					}
				}
			});
		} catch (Exception e) {
			System.out.println("Oracle检测错误：" + e);
		}
	}

	// 处理事件内容
	private void handleTransEvent(Log log, Function function) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), function.getOutputParameters());
			int inx = 0;
			String address = ""; 					// 保险客户EOA
			BigInteger recordInx = BigInteger.ZERO; // 病历序号
			BigInteger days = BigInteger.ZERO; 		// 住院天数
			BigInteger money = BigInteger.ZERO; 	// 住院金额

			for (Type type : nonIndexedValues) {
				// 第一个参数是address
				if (inx == 0) {
					try {
						// 将地址转换成十六进制的字符串
						address = Numeric.toHexStringWithPrefix((BigInteger) type.getValue());
					} catch (Exception e) {
					}
				}

				// 第二个参数是病历序号
				if (inx == 1) {
					recordInx = (BigInteger) type.getValue();
				}

				// 第三个参数是住院天数
				if (inx == 2) {
					days = (BigInteger) type.getValue();
				}

				// 第四个参数是住院金额
				if (inx == 3) {
					money = (BigInteger) type.getValue();
				}
				inx++;
			}
			
			System.out.println("保险受益人：" + address);
			System.out.println("病历序号：" + recordInx.longValueExact());
			System.out.println("住院天数：" + days.longValueExact());
			System.out.println("住院金额：" + money.longValueExact());
			
			// 拨款理赔金
			String payMoney = "" + (money.longValueExact()/1000);
			transferETH(insuranceCorp, address, insuranceCorpKey, "16888", payMoney);

		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}
}