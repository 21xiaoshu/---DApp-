package chap05.sec04;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.Transfer;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

public class OffLineSign {
	public static void main(String[] args) {
		try {
			// 连接区块链节点
			String blockchainNode = "http://127.0.0.1:8080/";
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 设置转出账户的地址与密码
			String pwd = "16888";
			String keyFile = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			Credentials credentials = WalletUtils.loadCredentials(pwd, keyFile);

			// 设置转入账户的地址
			String toEOA = "0xDC2801a98e4086b34E6BBaA6BC791D22DeA0e593";

			// 设置以太币的数量
			BigInteger ethValue = Convert.toWei("200.0", Convert.Unit.ETHER).toBigInteger();

			// 设置nonce随机数
			String fromEoA = "0x4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			EthGetTransactionCount ethGetTransactionCount = web3
					.ethGetTransactionCount(fromEoA, DefaultBlockParameterName.LATEST).sendAsync().get();
			BigInteger nonce = ethGetTransactionCount.getTransactionCount();

			// 设置燃料Gas
			BigInteger gasPrice = new BigInteger("" + 1);
			BigInteger gasLimit = new BigInteger("" + 30000);
			
			//创建RawTransaction对象
			RawTransaction rawTransaction = RawTransaction.createEtherTransaction(nonce, gasPrice, gasLimit, toEOA,
					ethValue);

			// 对交易进行签名与加密
			byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
			String hexValue = Numeric.toHexString(signedMessage);

			// 发送交易
			EthSendTransaction ethSendTransaction = web3.ethSendRawTransaction(hexValue).sendAsync().get();
			String transactionHash = ethSendTransaction.getTransactionHash();
			System.out.println("交易序号：" + transactionHash);

		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}