#!/usr/bin/env python3
"""
Wave 0 统一自动化验收脚手架（tools/v2/common.py）
支持各并发泳道通过 --base-url / --tenant-id 在独立端口跑回归，
提供通用登录、断言统计、并发竞态压测与对账辅助方法。
"""
import argparse
import concurrent.futures
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request


class TestClient:
    def __init__(self, base_url=None, tenant_id='1', timeout=20):
        self.base_url = (base_url or os.environ.get('MALL_BASE_URL') or 'http://127.0.0.1:48080').rstrip('/')
        self.tenant_id = str(tenant_id)
        self.timeout = timeout
        self.passed = 0
        self.failed = 0
        self.results = []

    def call(self, method, path, token=None, body=None, params=None, headers=None):
        url = self.base_url + path
        if params:
            url += '?' + urllib.parse.urlencode(params)
        data = json.dumps(body).encode('utf-8') if body is not None else None
        req = urllib.request.Request(url, data=data, method=method.upper())
        req.add_header('Content-Type', 'application/json')
        req.add_header('tenant-id', self.tenant_id)
        if token:
            req.add_header('Authorization', 'Bearer ' + token)
        if headers:
            for k, v in headers.items():
                req.add_header(k, v)
        try:
            with urllib.request.urlopen(req, timeout=self.timeout) as resp:
                raw = resp.read().decode('utf-8')
                return json.loads(raw) if raw else {'code': 0, 'data': None}
        except urllib.error.HTTPError as e:
            raw = e.read().decode('utf-8', errors='replace')
            try:
                parsed = json.loads(raw)
                parsed['_http_status'] = e.code
                return parsed
            except Exception:
                return {'code': -1, '_http_status': e.code, 'msg': raw}
        except Exception as e:
            return {'code': -1, 'msg': str(e)}

    def login_admin(self, username='admin', password='admin123'):
        res = self.call('POST', '/admin-api/system/auth/login',
                        body={'username': username, 'password': password})
        token = (res.get('data') or {}).get('accessToken')
        if not token:
            raise RuntimeError(f'Admin login failed: {res}')
        return token

    def login_member(self, mobile='13800138000', password='123456'):
        res = self.call('POST', '/app-api/member/auth/login',
                        body={'mobile': mobile, 'password': password})
        data = res.get('data') or {}
        token = data.get('accessToken')
        if not token:
            raise RuntimeError(f'Member login failed ({mobile}): {res}')
        return token, data.get('userId')

    def check(self, name, cond, extra=''):
        ok = bool(cond)
        if ok:
            self.passed += 1
        else:
            self.failed += 1
        self.results.append((name, ok, str(extra)))
        prefix = 'PASS' if ok else 'FAIL'
        suffix = f' | {extra}' if extra != '' else ''
        print(f'[{prefix}] {name}{suffix}')
        return ok

    def run_concurrent(self, fn, count=5):
        """并发执行同一回调 count 次，用于幂等与竞态互斥验证"""
        with concurrent.futures.ThreadPoolExecutor(max_workers=count) as pool:
            futs = [pool.submit(fn, i) for i in range(count)]
            return [f.result() for f in futs]

    def summary_and_exit(self, suite_name):
        total = self.passed + self.failed
        print(f'\n=== {suite_name}: {self.passed}/{total} PASSED, {self.failed} FAILED ===')
        sys.exit(0 if self.failed == 0 else 1)


def parse_args(default_base='http://127.0.0.1:48080'):
    parser = argparse.ArgumentParser()
    parser.add_argument('--base-url', default=os.environ.get('MALL_BASE_URL', default_base))
    parser.add_argument('--tenant-id', default=os.environ.get('MALL_TENANT_ID', '1'))
    return parser.parse_args()
