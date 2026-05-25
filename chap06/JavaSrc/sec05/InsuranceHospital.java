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

import chap06.com.alc.InsuranceContract;
import chap06.com.alc.SupplyChainContract;

public class InsuranceHospital {

	public static void main(String[] args) {
		new InsuranceHospital();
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

	public InsuranceHospital() {
		// step1. 添加病人信息
		//insPatient(hospitalKey, "16888", patient, "Jackie", "TPE");

		// step 2. 添加病历
		insRecord(hospitalKey, "16888", patient, "胸闷", "心脏病开刀", 10, 36000);
	}

	// 添加病人信息
	private void insPatient(String keyFile, String myPWD, String patient, String name, String addr) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账号和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);
			System.out.println("身份验证");

			// 获取合约封装对象
			InsuranceContract contract = InsuranceContract.load(contractAddr, web3, credentials,
					InsuranceContract.GAS_PRICE, InsuranceContract.GAS_LIMIT);
			System.out.println("获取合约");

			// 添加一笔病人信息
			contract.insPatient(patient, name, addr).send();

			System.out.println("添加病人信息");
		} catch (Exception e) {
			System.out.println("添加病人信息错误，错误：" + e);
		}
	}

	// 添加供应链交易
	private void insRecord(String keyFile, String myPWD, String patient, String symptom, String cause, int day, int money) {
		try {
			// 连接区块链节点
			Web3j web3 = Web3j.build(new HttpService(blockchainNode));

			// 指定密钥文件并进行账号和密码的验证
			Credentials credentials = WalletUtils.loadCredentials(myPWD, keyFile);
			System.out.println("身份验证");

			// 获取合约封装对象
			InsuranceContract contract = InsuranceContract.load(contractAddr, web3, credentials,
					InsuranceContract.GAS_PRICE, InsuranceContract.GAS_LIMIT);
			System.out.println("获取合约");

			// 添加一笔离院信息
			contract.insRecord(patient, symptom, cause, new BigInteger("" + day), new BigInteger("" + money)).send();
			System.out.println("添加离院信息");
			
		} catch (Exception e) {
			System.out.println("添加离院信息错误，错误：" + e);
		}
	}
}