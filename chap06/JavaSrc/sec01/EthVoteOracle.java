package chap06.sec01;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Uint;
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

import chap06.com.alc.EthVoting;
import rx.Subscription;
import rx.functions.Action1;

public class EthVoteOracle {
	public static void main(String[] args) {
		new EthVoteOracle();
	}

	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 获取合约封装对象
	private static String contractAddr = "0x969df30e59d0ac27a012145a3d15627611a9c82e";

	public EthVoteOracle() {
		try {
			// 连接区块链节点

			Admin web3 = Admin.build(new HttpService(blockchainNode));

			// 设置过滤条件
			EthFilter filter = new EthFilter(DefaultBlockParameterName.EARLIEST, DefaultBlockParameterName.LATEST,
					contractAddr);

			String vote_topicHash = Hash.sha3String("vote");
			System.out.println("过滤topic(vote) hash：" + vote_topicHash);

			// 附议事件Log，EOA与timestamp
			Function voteLog = new Function("", Collections.<Type>emptyList(), 
			        Arrays.asList(
					    new TypeReference<Uint>() {    },
						new TypeReference<Uint>() {
			}));

			String propose_topicHash = Hash.sha3String("propose");
			System.out.println("过滤topic(propose) hash：" + propose_topicHash);

			// 提案事件Log，EOA与timestamp
			Function proposeLog = new Function("", Collections.<Type>emptyList(),
					Arrays.asList(
					    new TypeReference<Uint>() {    },
					    new TypeReference<Uint>() {
					}));

			// 持续检测事件
			Subscription subscription = web3.ethLogObservable(filter).subscribe(new Action1<Log>() {
				public void call(Log log) {
					List<String> list = log.getTopics();

					// 轮询事件中的Topic
					for (String topic : list) {
						System.out.println("topic:" + topic);
						System.out.println("合约地址：" + log.getAddress() + "," + log.getData());

						if (topic.equals(vote_topicHash)) {
							System.out.println("处理附议事件");
							handleVoteEvent(log, voteLog);
						}

						if (topic.equals(propose_topicHash)) {
							System.out.println("处理提案事件");
							handleProposeEvent(log, proposeLog);
						}
					}

					System.out.println("=========================");
				}
			});
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}

	// 处理附议事件
	private void handleVoteEvent(Log log, Function function) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), function.getOutputParameters());
			int inx = 0;
			String address = ""; // 附议EOA
			BigInteger timestamp = BigInteger.ZERO; // 附议时间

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
					// 第二个参数是附议时间
					timestamp = (BigInteger) type.getValue();
				}
				inx++;
			}

			// 将获取的区块时间转换成易读的时间格式
			Calendar bolckTimeCal = Calendar.getInstance();
			SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

			// 将以秒为单位的结果乘上1000，转变成百万分之一秒
			bolckTimeCal.setTimeInMillis(timestamp.longValueExact() * 1000);

			// 显示执行结果
			System.out.println("附议事件，EOA：" + address);
			System.out.println("区块时间(UNIX)：" + timestamp.longValueExact());
			System.out.println("区块时间(高可读性)：" + timeFormat.format(bolckTimeCal.getTime()));
		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}

	// 处理提案事件
	private void handleProposeEvent(Log log, Function function) {
		try {
			List<Type> nonIndexedValues = FunctionReturnDecoder.decode(log.getData(), function.getOutputParameters());
			int inx = 0;
			BigInteger pId = BigInteger.ZERO; // 提案的键
			BigInteger timestamp = BigInteger.ZERO; // 附议时间

			for (Type type : nonIndexedValues) {
				System.out.println("Type String:" + type.getTypeAsString());
				System.out.println("Type Value:" + type.getValue());
				if (inx == 0) {
					// 第一个参数是提案ID
					pId = (BigInteger) type.getValue();
				} else {
					// 第二个参数是提案期限
					timestamp = (BigInteger) type.getValue();
				}
				inx++;
			}

			// 查询提案内容
			System.out.println("提案事件，PID：" + pId.longValueExact());
	
		} catch (Exception e) {
			System.out.println("Error:" + e);
		}
	}	

}