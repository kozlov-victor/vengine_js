// variables
this;
a = (1 + 2) * 2;
b = a + 2;
var c;
var d = c + a + 1;

// function declaration
var fn = function fnName(a,b,c,d){
    console.log(a + b + c + d);
    return 1;
};

var fn2 = function(){};
/*
 *
 multiline comment
 */
// function call
fn(1,2,3,4);

// objects
var obj = {};
obj.a = 1;
obj.b = 2;
var obj2 = {a:1, b:2};
var obj3 = {a:1, b:2, c:{a:1, b:2}};
var obj4 = {a:1, b:2, c:{a:1, b:2, c:{a:1, b:2}}};

// comma operator
d = 1,2,3;

// closure
(function(){
    "closure";
})("arg1", "arg2");

// arrays
arr = [];
arr = [1,2,3,[],4,5];
arr.push(1);
arr.push(2);
arr.push(3);
arr.push([]);
arr.push(4);
arr.push(5);
arr.pop();
arr.shift();
arr.unshift(1);
arr.unshift(2);
arr.unshift(3);
arr.unshift(4);
arr.unshift(5);
arr.splice(1, 2);
arr.splice(1, 2, 1, 2, 3);

// modulus
modulus = 7 % 2;
// short-hand assignments
a += 1;
a -= 1;
a *= 1;
a /= 1;
a %= 1;

// for loop 0
for (i = 0; i < 10; i++) {}

// for loop 1
for (i = 0; i < 10; i++) {
    console.log(i);
}

// for loop 2
for (var i = 0; i < 10; i++) {
    console.log(i);
}

// for loop 3
for (var i = 0, j = 1; i < 10; i++, j++) {
    console.log(i);
}

// for loop 4
for (;;) {
    if (false) continue;
    break;
}

// for loop 5
for (;;) break;

// for in
for (var key in obj) {}
for (key in obj) {}

// in, instanceof
'test' in window;
null instanceof Array;

// void expression
void 0;
void 1+1;
void function test() {
    console.log("test function executed");
};