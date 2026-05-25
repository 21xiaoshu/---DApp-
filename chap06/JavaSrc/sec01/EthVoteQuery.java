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

public class EthVoteQuery {
	public static void main(String[] args) {
		new EthVoteQuery();
	}

	private static String blockchainNode = "http://127.0.0.1:8080/";

	// 获取合约封装对象
	private static String contractAddr = "0x969df30e59d0ac27a012145a3d15627611a9c82e";

	public EthVoteQuery() {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账户和密码的验证
			String coinBaseFile = "C:\\MyGeth\\node01\\keystore\\UTC--2018-05-12T05-36-09.868221900Z--4cd063815f7f7a26504ae42a3693b4bbdf0b9b1a";
			String myPWD = "16888";
			Credentials credentials = WalletUtils.loadCredentials(myPWD, coinBaseFile);

			// 通过合约封装对象进行部署
			long startTime = System.currentTimeMillis();

			// 指定提案的查询
			BigInteger pId = new BigInteger("" + 1540916078);
			
			// 获取合约封装对象
			EthVoting contract = EthVoting.load(contractAddr, web3, credentials, EthVoting.GAS_PRICE,
					EthVoting.GAS_LIMIT);

			// 设置持有人与数字资产
			System.out.println("提案标题：" + contract.getProposalName(pId).send());
			System.out.println("提案内容：" + contract.getProposalCtx(pId).send());
			System.out.println("附议人数：" + contract.getProposalVCnt(pId).send());

			// 获取附议时间
			BigInteger blockTime = contract.getProposalLimit(pId).send();

			// 将获取的区块时间转换成易读的时间格式
			Calendar bolckTimeCal = Calendar.getInstance();
			SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

			// 将以秒为单位的结果乘上1000，转变成百万分之一秒
			bolckTimeCal.setTimeInMillis(blockTime.longValueExact() * 1000);

			// 显示执行结果
			System.out.println("区块时间(UNIX)：" + blockTime.longValueExact());
			System.out.println("区块时间(高可读性)：" + timeFormat.format(bolckTimeCal.getTime()));
		} catch (Exception e) {
			System.out.println("交易错误：" + e);
		}
	}
}