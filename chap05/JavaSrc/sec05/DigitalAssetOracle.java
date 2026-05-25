package chap05.sec05;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Uint;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.Hash;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.http.HttpService;
import org.web3j.utils.Numeric;

import chap05.com.alc.DigitalAssetContract;
import rx.Subscription;
import rx.functions.Action1;

public class DigitalAssetOracle {

	public static void main(String[] args) {
		new DigitalAssetOracle();
	}

	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 获取合约封装对象
	private static String contractAddr = "0x0a60d53892adefcbe216178c27dfb43164491c79";

	public DigitalAssetOracle() {
		try {
			// 连接区块链节点

			Admin web3 = Admin.build(new HttpService(blockchainNode));

			// 设置过滤条件
			EthFilter filter = new EthFilter(DefaultBlockParameterName.EARLIEST, DefaultBlockParameterName.LATEST,
					contractAddr);

			// 目前尚无法使用
			// filter.addSingleTopic(topicStrHash);
			// filter.addOptionalTopics(topicStrHash);

			// 只监听topic 为 buy 的事件
			String buy_topicHash = Hash.sha3String("buy");
			System.out.println("过滤topic(buy) hash:" + buy_topicHash);

			// Buy事件的日志内容，第一个是address，第二个是uint256
			Function buyLog = new Function("", Collections.<Type>emptyList(), Arrays.asList(new TypeReference<Uint>() {
			}, new TypeReference<Uint>() {
			}));

			String err_topicHash = Hash.sha3String("err");
			System.out.println("过滤topic(err) hash：" + err_topicHash);

			Function errLog = new Function("", Collections.<Type>emptyList(), Arrays.asList(new TypeReference<Uint>() {
			}, new TypeReference<Uint>() {
			}));

			String set_topicHash = Hash.sha3String("set");
			System.out.println("过滤topic(set) hash：" + set_topicHash);

			// Set事件的日志内容，第一个是address，第二个是uint256
			Function setLog = new Function("", Collections.<Type>emptyList(), Arrays.asList(new TypeReference<Uint>() {
			}, new TypeReference<Utf8String>() {
			}));
			
			// 持续监听事件
			Subscription subscription = web3.ethLogObservable(filter).subscribe(new Action1<Log>() {
				public void call(Log log) {
					List<String> list = log.getTopics();

					// 轮询事件中的Topic
					for (String topic : list) {
						System.out.println("topic:" + topic);
						System.out.println("合约地址：" + log.getAddress() + "," + log.getData());

						if (topic.equals(buy_topicHash)) {
							System.out.println("处理Buy事件");
							handleBuyEvent(log, buyLog);
						}

						if (topic.equals(err_topicHash)) {
							System.out.println("处理Error事件");
							handleErrEvent(log, errLog);
						}

						if (topic.equals(set_topicHash)) {
							System.out.println("设置事件");
							handleSetEvent(log, setLog);
						}
					}
					
					System.out.println("=========================");
				}
			});

			// 取消监听
			subscription.unsubscribe();
		} catch (Exception e) {
			System.out.println("Oracle错误：" + e);
		}
	}

	// 处理Buy事件
	private void handleBuyEvent(Log log, Function buyLog) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), buyLog.getOutputParameters());
			int inx = 0;
			String address = ""; // 购买账户EOA
			BigInteger money = BigInteger.ZERO; // 购买金额

			for (Type type : nonIndexedValues) {
				System.out.println("Type String:" + type.getTypeAsString());
				System.out.println("Type Value:" + type.getValue());
				if (inx == 0) {
					// 第一个参数是address
					try {
						// 将地址转换成十六进制的字符串
						address = Numeric.toHexStringWithPrefix((BigInteger) type.getValue());
					} catch (Exception e) {
						System.out.println("convert error:" + e);
					}
				} else {
					// 第二个参数是传入的金额
					money = (BigInteger) type.getValue();
				}
				inx++;
			}

			System.out.println("Buy事件，购买EOA：" + address);
			System.out.println("Buy事件，购买金额：" + money);

			// 写入所购买的数字资产
			callbackContract(address, "PO_ABC16888");

		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}

	// 处理Set事件
	private void handleSetEvent(Log log, Function setLog) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), setLog.getOutputParameters());
			int inx = 0;
			String address = ""; // 购买账户EOA
			String license = ""; // 数字资产

			for (Type type : nonIndexedValues) {
				System.out.println("Type String:" + type.getTypeAsString());
				System.out.println("Type Value:" + type.getValue());
				if (inx == 0) {
					// 第一个参数是address
					try {
						// 将地址转换成十六进制的字符串
						address = Numeric.toHexStringWithPrefix((BigInteger) type.getValue());
					} catch (Exception e) {
						System.out.println("convert error:" + e);
					}
				} else {
					// 第二个参数是数字资产
					license = (String) type.getValue();
				}
				inx++;
			}

			System.out.println("Set事件，购买EOA：" + address);
			System.out.println("Set事件，数字资产：" + license);
		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}

	// 处理Err事件
	private void handleErrEvent(Log log, Function errLog) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), errLog.getOutputParameters());
			int inx = 0;
			String address = ""; // 购买账户EOA
			BigInteger money = BigInteger.ZERO; // 购买金额

			for (Type type : nonIndexedValues) {
				System.out.println("Type String:" + type.getTypeAsString());
				System.out.println("Type Value:" + type.getValue());
				if (inx == 0) {
					// 第一个参数是address
					try {
						// 将地址转换成十六进制的字符串
						address = Numeric.toHexStringWithPrefix((BigInteger) type.getValue());
					} catch (Exception e) {
						System.out.println("convert error:" + e);
					}
				} else {
					// 第二个参数是传入的金额
					money = (BigInteger) type.getValue();
				}
				inx++;
			}

			System.out.println("Err事件，购买EOA：" + address);
			System.out.println("Err事件，购买金额：" + money);
		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}

	private void callbackContract(String owner, String license) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并验证账户和密码
			String coinBaseFile = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 通过合约封装对象进行部署
			long startTime = System.currentTimeMillis();

			// 获取合约封装对象
			DigitalAssetContract contract = DigitalAssetContract.load(contractAddr, web3, credentials,
					DigitalAssetContract.GAS_PRICE, DigitalAssetContract.GAS_LIMIT);

			// 设置数字资产拥有者与数字资产
			contract.setOwner(owner, license).send();

			long endTime = System.currentTimeMillis();
			System.out.println("合约运行时间：" + (endTime - startTime) + " ms");

		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}