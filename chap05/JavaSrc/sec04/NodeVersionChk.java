package chap05.sec04;

import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.Web3ClientVersion;
import org.web3j.protocol.http.HttpService;

public class NodeVersionChk {
	public static void main(String[] args) {
		try {
			// 连接区块链节点
			String blockchainNode = "http://127.0.0.1:8080/";
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 异步方式查询
			long startTime = System.currentTimeMillis();
			Web3ClientVersion nodeVer = web3.web3ClientVersion().sendAsync().get();
			long endTime = System.currentTimeMillis();
			System.out.println("版本查询（异步），花费：" + (endTime - startTime) + " ms. ver:" + nodeVer.getWeb3ClientVersion());

			// 同步方式查询
			startTime = System.currentTimeMillis();
			nodeVer = web3.web3ClientVersion().send();
			endTime = System.currentTimeMillis();
			System.out.println("版本查询（同步），花费：" + (endTime - startTime) + " ms. ver:" + nodeVer.getWeb3ClientVersion());

		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}