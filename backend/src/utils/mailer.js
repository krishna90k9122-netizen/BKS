const dns = require("dns");
const net = require("net");
const nodemailer = require("nodemailer");

function isEmailTransportConfigured() {
  return Boolean(
    (process.env.BREVO_API_KEY || "").trim() ||
      (process.env.RESEND_API_KEY || "").trim() ||
      ((process.env.SMTP_USER || "").trim() && (process.env.SMTP_PASS || "").trim())
  );
}

function parseSenderInfo() {
  const rawFrom = (process.env.SMTP_FROM || process.env.SMTP_USER || "").trim();
  const match = rawFrom.match(/^(.*)<([^>]+)>$/);
  if (match) {
    return {
      name: match[1].trim().replace(/^"|"$/g, "") || "BKS Delivery",
      email: match[2].trim(),
    };
  }
  return {
    name: "BKS Delivery",
    email: rawFrom || (process.env.SMTP_USER || "").trim(),
  };
}

function buildOtpEmailContent(otpCode) {
  return {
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
  };
}

async function sendViaBrevoApi(toEmail, content) {
  const apiKey = (process.env.BREVO_API_KEY || "").trim();
  const sender = parseSenderInfo();
  if (!sender.email) {
    throw new Error("SMTP_USER or SMTP_FROM sender email is required for Brevo");
  }

  const resp = await fetch("https://api.brevo.com/v3/smtp/email", {
    method: "POST",
    headers: {
      accept: "application/json",
      "content-type": "application/json",
      "api-key": apiKey,
    },
    body: JSON.stringify({
      sender,
      to: [{ email: toEmail }],
      subject: content.subject,
      htmlContent: content.html,
      textContent: content.text,
    }),
    signal: AbortSignal.timeout(12000),
  });

  if (!resp.ok) {
    const errBody = await resp.text();
    throw new Error(`Brevo API ${resp.status}: ${errBody.slice(0, 180)}`);
  }

  return { sent: true, provider: "brevo" };
}

async function sendViaResendApi(toEmail, content) {
  const apiKey = (process.env.RESEND_API_KEY || "").trim();
  const from = (process.env.RESEND_FROM || "BKS Delivery <onboarding@resend.dev>").trim();

  const resp = await fetch("https://api.resend.com/emails", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${apiKey}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      from,
      to: [toEmail],
      subject: content.subject,
      html: content.html,
      text: content.text,
    }),
    signal: AbortSignal.timeout(12000),
  });

  if (!resp.ok) {
    const errBody = await resp.text();
    throw new Error(`Resend API ${resp.status}: ${errBody.slice(0, 180)}`);
  }

  return { sent: true, provider: "resend" };
}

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

async function getSmtpTransporter() {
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
    connectionTimeout: 8000,
    greetingTimeout: 8000,
    socketTimeout: 10000,
    auth: { user, pass },
  });
}

async function sendEmailOtp(toEmail, otpCode) {
  const content = buildOtpEmailContent(otpCode);

  if ((process.env.BREVO_API_KEY || "").trim()) {
    return sendViaBrevoApi(toEmail, content);
  }
  if ((process.env.RESEND_API_KEY || "").trim()) {
    return sendViaResendApi(toEmail, content);
  }

  const transporter = await getSmtpTransporter();
  if (!transporter) {
    return { sent: false, reason: "Email provider not configured in environment variables" };
  }

  const fromAddress = (process.env.SMTP_FROM || process.env.SMTP_USER).trim();
  await transporter.sendMail({
    from: fromAddress,
    to: toEmail,
    subject: content.subject,
    text: content.text,
    html: content.html,
  });

  return { sent: true, provider: "smtp" };
}

module.exports = {
  isEmailTransportConfigured,
  sendEmailOtp,
};
