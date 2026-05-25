package chap06.sec02;

import java.util.List;

import org.web3j.crypto.Hash;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.http.HttpService;

import rx.Subscription;
import rx.functions.Action1;

public class AuctionOracle {
	public static void main(String[] args) {
		new AuctionOracle();
	}

	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 获取合约封装对象
	private static String contractAddr = "0xbe345136765beeb324c1d2be583dfd199067a287";

	public AuctionOracle() {
		try {
			// 连接区块链节点

			Admin web3 = Admin.build(new HttpService(blockchainNode));

			// 设置过滤条件
			EthFilter filter = new EthFilter(DefaultBlockParameterName.EARLIEST, DefaultBlockParameterName.LATEST,
					contractAddr);

			String evn01 = Hash.sha3String("bidEvn");
			String evn02 = Hash.sha3String("HighBid");
			String evn03 = Hash.sha3String("AuctionSS");
			String evn04 = Hash.sha3String("AuctionEE");

			// 持续检测事件
			Subscription subscription = web3.ethLogObservable(filter).subscribe(new Action1<Log>() {
				public void call(Log log) {
					List<String> list = log.getTopics();

					// 轮询事件中的Topic
					for (String topic : list) {
						System.out.println("topic:" + topic);
						
						if (topic.equals(evn01)) {
							System.out.println("出价");
						}

						if (topic.equals(evn02)) {
							System.out.println("最高价");
						}

						if (topic.equals(evn03)) {
							System.out.println("拍卖开始");
						}

						if (topic.equals(evn04)) {
							System.out.println("拍卖结束");
						}
						
						System.out.println("合约地址：" + log.getAddress() + "," + log.getData());
					}

					System.out.println("=========================");
				}
			});
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}