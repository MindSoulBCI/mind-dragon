package cn.mindsoul.pico.wishdragon.domain.model
import cn.mindsoul.pico.wishdragon.i18n.tr
import java.security.SecureRandom
/** Simulation only: this code is displayed locally and never verifies mailbox ownership. */
class LocalVerification(private val now:()->Long={System.nanoTime()/1_000_000},private val generate:()->String={"%06d".format(SecureRandom().nextInt(1000000))}) {
 private data class Challenge(val email:String,val purpose:String,val code:String,val expires:Long,var attempts:Int=0)
 private var challenge:Challenge?=null
 private var lastIssued:Long?=null
 fun issue(email:String,purpose:String):String {
 val time=now()
 lastIssued?.let{if(time-it<60000)return tr("请等待 ${((60000-(time-it)+999)/1000)} 秒后重新获取","Please wait ${((60000-(time-it)+999)/1000)}s before requesting again")}
 val code=generate();challenge=Challenge(email,purpose,code,time+300000);lastIssued=time
 return tr("本机模拟验证码：$code（5分钟有效，不发送邮件）","Local demo code: $code (valid 5 min, no email sent)")
 }
 fun verify(email:String,purpose:String,code:String):String {
 val c=challenge?:return tr("请先获取本机模拟验证码","Please get a local demo code first")
 if(c.email!=email||c.purpose!=purpose)return tr("邮箱或验证用途已变化，请重新获取验证码","Email or purpose changed. Please request a new code.")
 if(now()>=c.expires){challenge=null;return tr("验证码已过期，请重新获取","Code expired. Please request a new one.")}
 if(c.attempts>=5)return tr("错误次数过多，请重新获取验证码","Too many attempts. Please request a new code.")
 if(c.code!=code.trim()){c.attempts++;return tr("验证码不正确","Incorrect code")}
 challenge=null
 return ""
 }
}
