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
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.http.HttpService;
import org.web3j.utils.Numeric;

import chap06.com.alc.EthVoting;
import rx.Subscription;
import rx.functions.Action1;

public class EthVotePropose {
	public static void main(String[] args) {
		new EthVotePropose();
	}

	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 获取合约封装对象
	private static String contractAddr = "0x969df30e59d0ac27a012145a3d15627611a9c82e";

	public EthVotePropose() {

		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);
			
			// 获取合约封装对象
			EthVoting contract = EthVoting.load(contractAddr, web3, credentials, EthVoting.GAS_PRICE,
					EthVoting.GAS_LIMIT);

			// 获取区块时间
			BigInteger blockTime = contract.getBlockTime().send();

			// 将获取的区块时间转换成易读的时间格式
			Calendar bolckTimeCal = Calendar.getInstance();
			SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

			// 将以秒为单位的结果乘上1000，转变成百万分之一秒
			bolckTimeCal.setTimeInMillis(blockTime.longValueExact() * 1000);

			// 显示执行结果
			System.out.println("区块时间(UNIX)：" + blockTime.longValueExact());
			System.out.println("区块时间(高可读性)：" + timeFormat.format(bolckTimeCal.getTime()));

			// 设置附议时间为5分钟后
			bolckTimeCal.add(Calendar.MINUTE, 5);
			long proposalLimit = bolckTimeCal.getTimeInMillis();

			// 新增提案
			contract.createProposal("广增公交车专用道", "避免与机动车争道", new BigInteger("" + (long) (proposalLimit / 1000))).send();
			
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}