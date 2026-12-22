package com.acs.sim.acssim.brw;

import java.util.Base64;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.ModelAndView;

import com.acs.sim.acssim.utils.ApiService;

@Service
public class AreqBrwTriggerService {
    public static final String DEFAULT_URL_AREQ = "https://acsuat.fssnet.co.in/authserveremv/5959/R/areq.htm";
    public static final String DEFAULT_JSON_AREQ = "{\"acctID\":\"23232301\",\"acctNumber\":\"6521852000000101\",\"acctType\":\"01\",\"acquirerBIN\":\"400551\",\"acquirerMerchantID\":\"123456789\",\"addrMatch\":\"Y\",\"billAddrCity\":\"Chennai\",\"billAddrCountry\":\"840\",\"billAddrLine1\":\"4212 lorrENDR\",\"billAddrLine2\":\"APT#102\",\"billAddrLine3\":\"APT#123202\",\"billAddrPostCode\":\"12345\",\"billAddrState\":\"TN\",\"browserAcceptHeader\":\"text/html\",\"browserColorDepth\":\"8\",\"browserIP\":\"10.55.92.127\",\"browserJavaEnabled\":true,\"browserJavascriptEnabled\":true,\"browserLanguage\":\"en-US\",\"browserScreenHeight\":\"400\",\"browserScreenWidth\":\"250\",\"browserTZ\":\"2100\",\"browserUserAgent\":\"Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/56.0.2924.87 Safari/537.36\",\"cardExpiryDate\":\"2406\",\"cardholderName\":\"NeoMerch\",\"deviceChannel\":\"02\",\"dsReferenceNumber\":\"DSServerRef123456\",\"dsTransID\":\"0fdf0f56-053b-457f-bae1-e77e966f66ca\",\"dsURL\":\"http://10.44.75.191:8002/ACSDEMO2.0/Rreq.htm\",\"email\":\"dummy@email.com\",\"homePhone\":{\"cc\":\"1\",\"subscriber\":\"1234567899\"},\"mcc\":\"1234\",\"merchantCountryCode\":\"203\",\"merchantName\":\"NeoMerchant\",\"merchantURL\":\"http://www.merchanturl.com\",\"messageCategory\":\"01\",\"messageExtension\":[{\"criticalityIndicator\":false,\"data\":{\"A000000004-merchantData\":{}},\"id\":\"A000000004-merchantData\",\"name\":\"testUnrecognisedNonCriticalExtensionField1\"}],\"messageType\":\"AReq\",\"messageVersion\":\"2.2.0\",\"mobilePhone\":{\"cc\":\"1\",\"subscriber\":\"1234567899\"},\"notificationURL\":\"http://127.0.0.1:8080/doCres\",\"purchaseAmount\":\"100\",\"purchaseCurrency\":\"360\",\"purchaseDate\":\"20210517000000\",\"purchaseExponent\":\"2\",\"purchaseInstalData\":\"002\",\"recurringExpiry\":\"20231205\",\"recurringFrequency\":\"0\",\"shipAddrCity\":\"Fremont\",\"shipAddrCountry\":\"840\",\"shipAddrLine1\":\"4212 lorrENDR\",\"shipAddrLine2\":\"APT#102\",\"shipAddrLine3\":\"APT#123202\",\"shipAddrPostCode\":\"65413\",\"shipAddrState\":\"CA\",\"threeDSCompInd\":\"Y\",\"threeDSRequestorAuthenticationInd\":\"04\",\"threeDSRequestorAuthenticationInfo\":{\"threeDSReqAuthData\":\"authenticationInformation\",\"threeDSReqAuthMethod\":\"01\",\"threeDSReqAuthTimestamp\":\"201609191254\"},\"threeDSRequestorChallengeInd\":\"03\",\"threeDSRequestorID\":\"V3DSTSReqTestID\",\"threeDSRequestorName\":\"V3DSTSReqTestName\",\"threeDSRequestorURL\":\"http://10.44.75.191:8002/ACSDEMO2.0/Rreq.htm\",\"threeDSServerOperatorID\":\"00000011\",\"threeDSServerRefNumber\":\"EMVCO3DSServerRef123456\",\"threeDSServerTransID\":\"3406be29-4c52-47f8-85f8-6e0a53d7106e\",\"threeDSServerURL\":\"https://V3DSTestSuite-V3DS.3dsecure.net/ds2\",\"threeRIInd\":\"01\",\"transType\":\"01\",\"workPhone\":{\"cc\":\"1\",\"subscriber\":\"1234567899\"}}";

    private Logger log = LoggerFactory.getLogger("Areq Browser Handler");

    private final ApiService apiServ;

    public AreqBrwTriggerService(ApiService apiServ) {
        this.apiServ = apiServ;
    }

    public ModelAndView triggerAreq(String areqUrl, String areqJson, Map<String,String> additionalParams) {
        String AresFromACS = null;
        ModelAndView mav = new ModelAndView("AresPage"); 
        
        log.debug("Sending Areq to " + areqUrl);

        additionalParams.remove("AreqUrl");
        additionalParams.remove("AreqJson");
        areqJson = replaceDynamicParams(areqJson, additionalParams);

        AresFromACS = apiServ.doPostReq(areqUrl, areqJson);
        
        JSONObject AresFromACSJSON = new JSONObject(AresFromACS);
        if("c".equalsIgnoreCase(AresFromACSJSON.getString("transStatus"))){
            mav.addObject("AresFromACS", AresFromACS);
            mav.addObject("CreqUrl", AresFromACSJSON.getString("acsURL"));
            // mav.addObject("CreqUrl", "https://fssapps.fssnetclouduat.com/ACSEmvServer/COMERA/V/creqBRW.htm");

            JSONObject creqJson = new JSONObject();
            creqJson.put("acsTransID", AresFromACSJSON.getString("acsTransID"));
            creqJson.put("challengeWindowSize", "02");
            creqJson.put("messageType", "CReq");
            creqJson.put("messageVersion", AresFromACSJSON.getString("messageVersion"));
            creqJson.put("threeDSServerTransID", AresFromACSJSON.getString("threeDSServerTransID"));
            mav.addObject("CreqJson", Base64.getUrlEncoder().encodeToString(creqJson.toString().getBytes()));

            return mav;
        }
        return null;
    }

    private String replaceDynamicParams(String theOriginalJson, Map<String,String> dynamicParamsToReplace) {
        
        JSONObject updatedJson = new JSONObject(theOriginalJson);
        
        for (String eachKey : dynamicParamsToReplace.keySet()) {
            String eachVal = dynamicParamsToReplace.get(eachKey);

            if(StringUtils.hasText(eachVal)){
                updatedJson.put(eachKey, eachVal);
            } 
        }

        return updatedJson.toString();
    }

}
