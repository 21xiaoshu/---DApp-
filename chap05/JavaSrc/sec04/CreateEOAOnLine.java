package chap05.sec04;

import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.admin.methods.response.NewAccountIdentifier;
import org.web3j.protocol.http.HttpService;

public class CreateEOAOnLine {
	public static void main(String[] args) {
		try {
			// 连接区块链节点
			String blockchainNode = "http://127.0.0.1:8080/";
			Admin web3 = Admin.build(new HttpService(blockchainNode));

			// 设置新EOA的密码
			NewAccountIdentifier newEOA = web3.personalNewAccount("16888").send();

			// 获取新EOA的地址
			System.out.println("新账户地址：" + newEOA.getAccountId());
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}