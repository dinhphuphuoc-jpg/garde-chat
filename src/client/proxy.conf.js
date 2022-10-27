const PROXY_CONFIG = [
    {
        context: [
            "/action",
            "/bots",
            "/coordinator",
            "/coordinator/registerSession",
            "/coordinator/launch",
            "/callback",
            "/greet",
            "/greet/user",
            "/greet/admin",
            "/greet/userOrAdmin",
            "/greet/anonymous",
            "/user",
            "/proxy",
            "/signin",
            "/signup",
            "/refreshToken",
            "/changePassword",
        ],
        target: "http://emersonu.xgubo.com:8080/ubot/",
        secure: false
    }
];

module.exports = PROXY_CONFIG;
