const dns = require("dns");
const net = require("net");
const nodemailer = require("nodemailer");

async function resolveSmtpHost(smtpHost) {
  if (!smtpHost || net.isIP(smtpHost)) {
    return smtpHost;
  }
  // Use OS dns.lookup first because Node c-ares dns.resolve4 can time out on Windows networks
  try {
    const ipv4 = await dns.promises.lookup(smtpHost, { family: 4 });
    return ipv4.address;
  } catch {
    try {
      const anyIp = await dns.promises.lookup(smtpHost);
      return anyIp.address;
    } catch {
      return smtpHost;
    }
  }
}

async function getTransporter() {
  const user = (process.env.SMTP_USER || "").trim();
  const pass = (process.env.SMTP_PASS || "").trim();
  if (!user || !pass) {
    return null;
  }

  const smtpHost = (process.env.SMTP_HOST || "smtp.gmail.com").trim();
  const resolvedHost = await resolveSmtpHost(smtpHost);
  const port = Number(process.env.SMTP_PORT) || 587;

  return nodemailer.createTransport({
    host: resolvedHost,
    servername: smtpHost,
    port,
    secure: port === 465,
    tls: { servername: smtpHost },
    auth: { user, pass },
  });
}

async function sendEmailOtp(toEmail, otpCode) {
  const transporter = await getTransporter();
  if (!transporter) {
    return { sent: false, reason: "SMTP credentials not configured in backend/.env" };
  }

  const fromAddress = (process.env.SMTP_FROM || process.env.SMTP_USER).trim();
  await transporter.sendMail({
    from: fromAddress,
    to: toEmail,
    subject: `${otpCode} is your BKS Delivery verification code`,
    text: `Your BKS Delivery OTP is ${otpCode}. It is valid for 5 minutes. Do not share this code with anyone.`,
    html: `
      <div style="font-family:Arial,sans-serif;max-width:460px;margin:auto;border:1px solid #eceff3;border-radius:14px;overflow:hidden;">
        <div style="background:#FFBF00;padding:18px 22px;color:#111216;">
          <h2 style="margin:0;font-size:20px;">BKS • All-in-One Delivery Solutions</h2>
        </div>
        <div style="padding:22px;color:#111216;background:#ffffff;">
          <p style="margin-top:0;">Use the verification code below to sign in to your BKS account:</p>
          <div style="font-size:30px;font-weight:800;letter-spacing:6px;background:#FFF8DB;border:1px solid #FFBF00;border-radius:10px;padding:14px;text-align:center;margin:18px 0;">
            ${otpCode}
          </div>
          <p style="font-size:13px;color:#4B5563;margin-bottom:0;">This code expires in 5 minutes. If you did not request this, you can safely ignore this email.</p>
        </div>
      </div>
    `,
  });

  return { sent: true };
}

module.exports = { sendEmailOtp };
